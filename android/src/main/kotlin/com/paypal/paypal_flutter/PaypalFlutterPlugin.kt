package com.paypal.paypal_flutter

import android.app.Activity
import android.content.Intent
import android.util.Log
import com.paypal.android.corepayments.CoreConfig
import com.paypal.android.corepayments.Environment
import com.paypal.android.paypalwebpayments.PayPalPresentAuthChallengeResult
import com.paypal.android.paypalwebpayments.PayPalWebCheckoutClient
import com.paypal.android.paypalwebpayments.PayPalWebCheckoutFinishStartResult
import com.paypal.android.paypalwebpayments.PayPalWebCheckoutRequest
import com.paypal.flutter.android.PayPalFlutterApi
import com.paypal.flutter.android.PayPalHostApi
import io.flutter.embedding.engine.plugins.FlutterPlugin
import io.flutter.embedding.engine.plugins.activity.ActivityAware
import io.flutter.embedding.engine.plugins.activity.ActivityPluginBinding
import io.flutter.plugin.common.MethodCall
import io.flutter.plugin.common.MethodChannel
import io.flutter.plugin.common.MethodChannel.MethodCallHandler
import io.flutter.plugin.common.MethodChannel.Result
import io.flutter.plugin.common.PluginRegistry

private const val URL_SCHEME = "com.paypal.android.flutter"

/** PayPal */
class PaypalFlutterPlugin : FlutterPlugin, ActivityAware, MethodCallHandler,
    PluginRegistry.NewIntentListener, PayPalHostApi {
    // The MethodChannel that will the communication between Flutter and native Android
    //
    // This local reference serves to register the plugin with the Flutter Engine and unregister it
    // when the Flutter Engine is detached from the Activity
    private lateinit var channel: MethodChannel

    private var authState: String? = null

    private var activity: Activity? = null
    private var payPalClient: PayPalWebCheckoutClient? = null

    private var payPalFlutterApi: PayPalFlutterApi? = null

    private var activityPluginBinding: ActivityPluginBinding? = null

    // Ref: https://github.com/gaaclarke/pigeon_plugin_example/blob/master/android/src/main/kotlin/com/example/pigeon_plugin/PigeonPlugin.kt
    override fun onAttachedToEngine(flutterPluginBinding: FlutterPlugin.FlutterPluginBinding) {
        Log.d("PayPal", "onAttachedToEngine")
        PayPalHostApi.setUp(flutterPluginBinding.binaryMessenger, this)
        payPalFlutterApi = PayPalFlutterApi(flutterPluginBinding.binaryMessenger)
//        channel = MethodChannel(flutterPluginBinding.binaryMessenger, "paypal_flutter")
//        channel.setMethodCallHandler(this)
    }

    override fun onMethodCall(
        call: MethodCall,
        result: Result
    ) {
        Log.d("PayPal", "onMethodCall")
        Log.d("PayPal", "Activity ref: $activity")
//        call.method?.let { methodName ->
//            when (methodName) {
//                "launchPayPal" -> {
//                    call.argument<String>("ORDER_ID")?.let { orderId ->
//                        activity?.let { activity ->
//                            val request = PayPalWebCheckoutRequest(orderId)
//                            when (val startResult = payPalClient?.start(activity, request)) {
//                                is PayPalPresentAuthChallengeResult.Success -> {
//                                    authState = startResult.authState
//                                }
//
//                                is PayPalPresentAuthChallengeResult.Failure -> TODO()
//                                null -> { /* this shouldn't happen, but do nothing */
//                                }
//                            }
//                        }
////                        Log.d("PayPal", "Launch PayPal with order_id: $orderId")
//                    }
//                    result.success(null)
//                }
//
//                "configure" -> {
//                    call.argument<String>("CLIENT_ID")?.let { clientId ->
//                        activity?.applicationContext?.let { appContext ->
//                            val config = CoreConfig(clientId, environment = Environment.SANDBOX)
//                            payPalClient = PayPalWebCheckoutClient(appContext, config, URL_SCHEME)
////                            Log.d("PayPal", "Configure with client_id: $clientId")
//                        }
//                    }
//                    result.success(null)
//                }
//
//                else -> result.notImplemented()
//            }
//        }
    }

    override fun onDetachedFromEngine(binding: FlutterPlugin.FlutterPluginBinding) {
        Log.d("PayPal", "onDetachedFromEngine")
//        channel.setMethodCallHandler(null)
        PayPalHostApi.setUp(binding.binaryMessenger, null)
        payPalFlutterApi = null
    }

    override fun onAttachedToActivity(binding: ActivityPluginBinding) {
        activityPluginBinding = binding
        binding.addOnNewIntentListener(this)
        activity = binding.activity
        Log.d("PayPal", "onAttachedToActivity: $activity")
    }

    override fun onDetachedFromActivityForConfigChanges() {
        activityPluginBinding?.removeOnNewIntentListener(this)
        activityPluginBinding = null
        activity = null
        Log.d("PayPal", "onDetachedFromActivityForConfigChanges")
    }

    override fun onReattachedToActivityForConfigChanges(binding: ActivityPluginBinding) {
        activityPluginBinding = binding
        binding.addOnNewIntentListener(this)
        activity = binding.activity
        Log.d("PayPal", "onReattachedToActivityForConfigChanges: $activity")
    }

    override fun onDetachedFromActivity() {
        activityPluginBinding = null
        activity = null
        Log.d("PayPal", "onDetachedFromActivity")
    }

    override fun onNewIntent(intent: Intent): Boolean {
//        channel.invokeMethod("woaaaah", emptyMap<String, String>())
        Log.d("PayPal", "onNewIntent: ${intent.data}")
        authState?.let { authState ->
            when (val finishResult = payPalClient?.finishStart(intent, authState)) {
                is PayPalWebCheckoutFinishStartResult.Success -> {
                    // TODO: investigate Event Streams since we dont need the result
                    // Ref: https://github.com/flutter/packages/blob/main/packages/pigeon/example/README.md#event-channel-example
                    payPalFlutterApi?.onPayPalResult {
                        // do nothing; we won't need a result
                    }
//                    channel.invokeMethod(
//                        "onPayPalStartResult",
//                        mapOf("payerId" to finishResult.payerId)
//                    )
//                    Log.d("PayPal", "SUCESSSSS!!!! Payer Id: ${finishResult.payerId}")
                }

                is PayPalWebCheckoutFinishStartResult.Canceled -> TODO()
                is PayPalWebCheckoutFinishStartResult.Failure -> TODO()
                PayPalWebCheckoutFinishStartResult.NoResult -> TODO()
                null -> { /* do nothing */
                }
            }
        }
        return false
    }

    override fun configure(clientId: String) {
        activity?.applicationContext?.let { appContext ->
            val config = CoreConfig(clientId, environment = Environment.SANDBOX)
            payPalClient = PayPalWebCheckoutClient(appContext, config, URL_SCHEME)
        }
    }

    override fun launchPayPal(request: com.paypal.flutter.android.PayPalWebCheckoutRequest) {
        activity?.let { activity ->
            val request = PayPalWebCheckoutRequest(request.orderId)
            when (val startResult = payPalClient?.start(activity, request)) {
                is PayPalPresentAuthChallengeResult.Success -> {
                    authState = startResult.authState
                }

                is PayPalPresentAuthChallengeResult.Failure -> TODO()
                null -> { /* this shouldn't happen, but do nothing */
                }
            }
        }
    }
}
