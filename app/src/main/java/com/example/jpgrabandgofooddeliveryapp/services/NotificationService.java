package com.example.jpgrabandgofooddeliveryapp.services;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import androidx.core.app.NotificationCompat;
import com.example.jpgrabandgofooddeliveryapp.R;
import com.example.jpgrabandgofooddeliveryapp.ui.NotificationPopupActivity;

public class NotificationService {
    private static final String CHANNEL_ID_ORDERS = "orders_channel";
    private static final String CHANNEL_ID_GENERAL = "general_channel";
    private static final int NOTIFICATION_ID_NEW_ORDER = 1001;
    private static final int NOTIFICATION_ID_ORDER_CONFIRMED = 1002;

    private Context context;
    private NotificationManager notificationManager;

    public NotificationService(Context context) {
        this.context = context;
        this.notificationManager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        createNotificationChannels();
    }

    private void createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            // Orders channel
            NotificationChannel ordersChannel = new NotificationChannel(
                    CHANNEL_ID_ORDERS,
                    "Order Notifications",
                    NotificationManager.IMPORTANCE_HIGH
            );
            ordersChannel.setDescription("Notifications for new orders and order updates");

            // General channel
            NotificationChannel generalChannel = new NotificationChannel(
                    CHANNEL_ID_GENERAL,
                    "General Notifications",
                    NotificationManager.IMPORTANCE_DEFAULT
            );
            generalChannel.setDescription("General app notifications");

            notificationManager.createNotificationChannel(ordersChannel);
            notificationManager.createNotificationChannel(generalChannel);
        }
    }

    // Notify store owner about new order
    public void notifyNewOrder(String storeName, String customerName, String orderId) {
        Intent intent = new Intent(context, NotificationPopupActivity.class);
        intent.putExtra("notification_type", "new_order");
        intent.putExtra("title", "New Order Received!");
        intent.putExtra("message", "You have received a new order from " + customerName + 
                " at " + storeName + ". Please check your order management to confirm or prepare the order.");
        intent.putExtra("order_id", orderId);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);

        PendingIntent pendingIntent = PendingIntent.getActivity(
                context,
                NOTIFICATION_ID_NEW_ORDER,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID_ORDERS)
                .setSmallIcon(R.drawable.ic_notification)
                .setColor(context.getResources().getColor(R.color.primary_blue))
                .setContentTitle("New Order Received!")
                .setContentText("Order from " + customerName + " at " + storeName)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)
                .setStyle(new NotificationCompat.BigTextStyle()
                        .bigText("You have received a new order from " + customerName +
                                ". Please check your order management to confirm or prepare the order."));

        notificationManager.notify(NOTIFICATION_ID_NEW_ORDER, builder.build());
    }

    // Notify student about order confirmation
    public void notifyOrderConfirmed(String storeName, String orderId) {
        Intent intent = new Intent(context, NotificationPopupActivity.class);
        intent.putExtra("notification_type", "order_confirmed");
        intent.putExtra("title", "Order Confirmed!");
        intent.putExtra("message", "Great news! Your order from " + storeName + 
                " has been confirmed and is being prepared. You can track your order status in real-time.");
        intent.putExtra("order_id", orderId);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);

        PendingIntent pendingIntent = PendingIntent.getActivity(
                context,
                NOTIFICATION_ID_ORDER_CONFIRMED,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID_ORDERS)
                .setSmallIcon(R.drawable.ic_notification)
                .setColor(context.getResources().getColor(R.color.primary_blue))
                .setContentTitle("Order Confirmed!")
                .setContentText("Your order from " + storeName + " has been confirmed")
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)
                .setStyle(new NotificationCompat.BigTextStyle()
                        .bigText("Great news! Your order from " + storeName +
                                " has been confirmed and is being prepared. You can track your order status in real-time."));

        notificationManager.notify(NOTIFICATION_ID_ORDER_CONFIRMED, builder.build());
    }

    // Notify student about order status updates (preparing, ready, out_for_delivery, delivered, cancelled)
    public void notifyOrderStatusUpdate(String storeName, String orderId, String type, String status) {
        String title;
        String message;
        int notificationId;
        
        switch (type) {
            case "order_preparing":
                title = "🍳 Order Being Prepared!";
                message = storeName + " is now preparing your order. It won't be long!";
                notificationId = 1003;
                break;
            case "order_ready":
                title = "✅ Order Ready!";
                message = "Your order from " + storeName + " is ready for pickup/delivery!";
                notificationId = 1004;
                break;
            case "order_out_for_delivery":
                title = "🚚 Order On The Way!";
                message = "Your order from " + storeName + " is out for delivery. Get ready!";
                notificationId = 1005;
                break;
            case "order_delivered":
                title = "🎉 Order Delivered!";
                message = "Your order from " + storeName + " has been delivered. Enjoy your meal!";
                notificationId = 1006;
                break;
            case "order_cancelled":
                title = "❌ Order Cancelled";
                message = "Your order from " + storeName + " has been cancelled.";
                notificationId = 1007;
                break;
            default:
                title = "Order Update";
                message = "Your order from " + storeName + " has been updated to: " + (status != null ? status : "unknown");
                notificationId = 1008;
        }
        
        Intent intent = new Intent(context, NotificationPopupActivity.class);
        intent.putExtra("notification_type", type);
        intent.putExtra("title", title);
        intent.putExtra("message", message);
        intent.putExtra("order_id", orderId);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);

        PendingIntent pendingIntent = PendingIntent.getActivity(
                context,
                notificationId,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID_ORDERS)
                .setSmallIcon(R.drawable.ic_notification)
                .setColor(context.getResources().getColor(R.color.primary_blue))
                .setContentTitle(title)
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(message));

        notificationManager.notify(notificationId, builder.build());
    }

    // General notification method
    public void showGeneralNotification(String title, String message, Intent targetIntent, int notificationId) {
        PendingIntent pendingIntent = PendingIntent.getActivity(
                context,
                notificationId,
                targetIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID_GENERAL)
                .setSmallIcon(R.drawable.ic_notification)
                .setColor(context.getResources().getColor(R.color.primary_blue))
                .setContentTitle(title)
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent);

        notificationManager.notify(notificationId, builder.build());
    }
}