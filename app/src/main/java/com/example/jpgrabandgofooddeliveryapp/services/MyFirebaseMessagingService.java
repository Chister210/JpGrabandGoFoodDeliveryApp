package com.example.jpgrabandgofooddeliveryapp.services;

import android.util.Log;
import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

public class MyFirebaseMessagingService extends FirebaseMessagingService {

    private static final String TAG = "MyFirebaseMsgService";

    @Override
    public void onMessageReceived(RemoteMessage remoteMessage) {
        Log.d(TAG, "From: " + remoteMessage.getFrom());

        // Check if message contains a data payload.
        if (remoteMessage.getData().size() > 0) {
            Log.d(TAG, "Message data payload: " + remoteMessage.getData());
        }

        // Check if message contains a notification payload.
        if (remoteMessage.getNotification() != null) {
            Log.d(TAG, "Message Notification Body: " + remoteMessage.getNotification().getBody());
        }

        // Handle the message
        handleMessage(remoteMessage);
    }

    @Override
    public void onNewToken(String token) {
        Log.d(TAG, "Refreshed token: " + token);
        // Send token to server
        sendRegistrationToServer(token);
    }

    private void handleMessage(RemoteMessage remoteMessage) {
        // Use the local notification service to show the notification
        NotificationService notificationService = new NotificationService(this);

        String type = remoteMessage.getData().get("type");
        String storeName = remoteMessage.getData().get("storeName");
        String customerName = remoteMessage.getData().get("customerName");
        String orderId = remoteMessage.getData().get("orderId");
        String status = remoteMessage.getData().get("status");

        if ("new_order".equals(type) && storeName != null && customerName != null && orderId != null) {
            notificationService.notifyNewOrder(storeName, customerName, orderId);
        } else if ("order_confirmed".equals(type) && storeName != null && orderId != null) {
            notificationService.notifyOrderConfirmed(storeName, orderId);
        } else if (type != null && type.startsWith("order_") && storeName != null && orderId != null) {
            // Handle all order status update notifications
            notificationService.notifyOrderStatusUpdate(storeName, orderId, type, status);
        }
    }

    private void sendRegistrationToServer(String token) {
        // Store the token in Firestore for the current user
        FirebaseService firebaseService = new FirebaseService(this);
        firebaseService.updateUserFCMToken(token);
    }
}
