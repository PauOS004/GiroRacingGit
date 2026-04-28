const { onDocumentWritten } = require("firebase-functions/v2/firestore");
const { initializeApp } = require("firebase-admin/app");
const { getFirestore } = require("firebase-admin/firestore");
const { getMessaging } = require("firebase-admin/messaging");

initializeApp();

/**
 * Triggered when a leaderboard entry is created or updated.
 * Sends a push notification to the previous #1 player if someone beats their score.
 */
exports.onLeaderboardUpdate = onDocumentWritten(
  "leaderboard/{userId}",
  async (event) => {
    const db = getFirestore();
    const messaging = getMessaging();

    const afterData = event.data?.after?.data();
    if (!afterData) return;

    const newScore = afterData.score;
    const scorerName = afterData.displayName;
    const scorerUid = afterData.uid;

    const leaderboardSnapshot = await db
      .collection("leaderboard")
      .orderBy("score", "desc")
      .limit(5)
      .get();

    const topPlayers = leaderboardSnapshot.docs.map((doc) => doc.data());

    if (topPlayers.length < 2) return;
    if (topPlayers[0].uid !== scorerUid) return;

    const previousLeader = topPlayers[1];
    if (previousLeader.uid === scorerUid) return;

    const userDoc = await db.collection("users").doc(previousLeader.uid).get();
    const userData = userDoc.data();
    if (!userData || !userData.fcmToken) return;

    const message = {
      token: userData.fcmToken,
      notification: {
        title: "You've been overtaken! 🏎️",
        body: `${scorerName} just beat your high score with ${newScore} points!`,
      },
      data: {
        type: "high_score_beaten",
        scorerName: scorerName,
        newScore: String(newScore),
      },
    };

    try {
      await messaging.send(message);
      console.log(`Notification sent to ${previousLeader.displayName}`);
    } catch (error) {
      console.error("Error sending notification:", error);
    }
  }
);

/**
 * Sends a welcome notification when a new user is created in Firestore.
 */
exports.onNewUser = onDocumentWritten("users/{userId}", async (event) => {
  const beforeData = event.data?.before?.data();
  const afterData = event.data?.after?.data();

  if (beforeData || !afterData) return;

  if (!afterData.fcmToken) return;

  const message = {
    token: afterData.fcmToken,
    notification: {
      title: "Welcome to GiroRacing! 🏁",
      body: `Hey ${afterData.displayName}, hit the track and set your first high score!`,
    },
  };

  try {
    const messaging = getMessaging();
    await messaging.send(message);
    console.log(`Welcome notification sent to ${afterData.displayName}`);
  } catch (error) {
    console.error("Error sending welcome notification:", error);
  }
});
