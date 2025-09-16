package com.paypal.paypal_flutter

import android.app.Activity
import android.util.Log
import com.paypal.android.corepayments.CoreConfig
import com.paypal.android.corepayments.Environment
import com.paypal.android.paypalwebpayments.PayPalWebCheckoutClient
import com.paypal.android.paypalwebpayments.PayPalWebCheckoutRequest
import io.flutter.embedding.engine.plugins.FlutterPlugin
import io.flutter.embedding.engine.plugins.activity.ActivityAware
import io.flutter.embedding.engine.plugins.activity.ActivityPluginBinding
import io.flutter.plugin.common.MethodCall
import io.flutter.plugin.common.MethodChannel
import io.flutter.plugin.common.MethodChannel.MethodCallHandler
import io.flutter.plugin.common.MethodChannel.Result

private const val URL_SCHEME = "com.paypal.android.flutter"

/** PayPal */
class PaypalFlutterPlugin : FlutterPlugin, ActivityAware, MethodCallHandler {
    // The MethodChannel that will the communication between Flutter and native Android
    //
    // This local reference serves to register the plugin with the Flutter Engine and unregister it
    // when the Flutter Engine is detached from the Activity
    private lateinit var channel: MethodChannel

    private var activity: Activity? = null
    private var payPalClient: PayPalWebCheckoutClient? = null

    override fun onAttachedToEngine(flutterPluginBinding: FlutterPlugin.FlutterPluginBinding) {
        Log.d("PayPal", "onAttachedToEngine")
        channel = MethodChannel(flutterPluginBinding.binaryMessenger, "paypal_flutter")
        channel.setMethodCallHandler(this)
    }

    override fun onMethodCall(
        call: MethodCall,
        result: Result
    ) {
        Log.d("PayPal", "onMethodCall")
        Log.d("PayPal", "Activity ref: $activity")
        call.method?.let { methodName ->
            when (methodName) {
                "launchPayPal" -> {
                    call.argument<String>("ORDER_ID")?.let { orderId ->
                        activity?.let { activity ->
                            val request = PayPalWebCheckoutRequest(orderId)
                            payPalClient?.start(activity, request)
                        }
//                        Log.d("PayPal", "Launch PayPal with order_id: $orderId")
                    }
                    result.success(null)
                }

                "configure" -> {
                    call.argument<String>("CLIENT_ID")?.let { clientId ->
                        activity?.applicationContext?.let { appContext ->
                            val config = CoreConfig(clientId, environment = Environment.SANDBOX)
                            payPalClient = PayPalWebCheckoutClient(appContext, config, URL_SCHEME)
//                            Log.d("PayPal", "Configure with client_id: $clientId")
                        }
                    }
                    result.success(null)
                }

                else -> result.notImplemented()
            }
        }
    }

    override fun onDetachedFromEngine(binding: FlutterPlugin.FlutterPluginBinding) {
        Log.d("PayPal", "onDetachedFromEngine")
        channel.setMethodCallHandler(null)
    }

    override fun onAttachedToActivity(binding: ActivityPluginBinding) {
        activity = binding.activity
        Log.d("PayPal", "onAttachedToActivity: $activity")
    }

    override fun onDetachedFromActivityForConfigChanges() {
        activity = null
        Log.d("PayPal", "onDetachedFromActivityForConfigChanges")
    }

    override fun onReattachedToActivityForConfigChanges(binding: ActivityPluginBinding) {
        activity = binding.activity
        Log.d("PayPal", "onReattachedToActivityForConfigChanges: $activity")
    }

    override fun onDetachedFromActivity() {
        activity = null
        Log.d("PayPal", "onDetachedFromActivity")
    }
}
