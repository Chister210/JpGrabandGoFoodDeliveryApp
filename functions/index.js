const {setGlobalOptions} = require("firebase-functions");
const {onCall} = require("firebase-functions/v2/https");
const logger = require("firebase-functions/logger");
const admin = require("firebase-admin");

setGlobalOptions({ maxInstances: 10 });

// Initialize Firebase Admin SDK
admin.initializeApp();

// Cloud Function to send FCM notifications
exports.sendFCMNotification = onCall(async (data, context) => {
  // Verify the request is authenticated
  if (!context.auth) {
    throw new functions.https.HttpsError('unauthenticated', 'Request must be authenticated');
  }

  try {
    const { token, title, body, data: notificationData } = data;

    if (!token || !title || !body) {
      throw new functions.https.HttpsError('invalid-argument', 'Missing required parameters: token, title, body');
    }

    // Build the FCM message
    const message = {
      token: token,
      notification: {
        title: title,
        body: body,
      },
      data: notificationData || {},
    };

    // Send the notification
    const response = await admin.messaging().send(message);

    logger.info('FCM notification sent successfully:', response);

    return {
      success: true,
      messageId: response,
    };

  } catch (error) {
    logger.error('Error sending FCM notification:', error);
    throw new functions.https.HttpsError('internal', 'Failed to send notification');
  }
});
