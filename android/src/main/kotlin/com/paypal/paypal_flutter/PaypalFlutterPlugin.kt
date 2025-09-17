package com.paypal.paypal_flutter

import android.app.Activity
import android.content.Intent
import com.paypal.android.corepayments.CoreConfig
import com.paypal.android.corepayments.Environment
import com.paypal.android.paypalwebpayments.PayPalPresentAuthChallengeResult
import com.paypal.android.paypalwebpayments.PayPalWebCheckoutClient
import com.paypal.android.paypalwebpayments.PayPalWebCheckoutFinishStartResult
import com.paypal.android.paypalwebpayments.PayPalWebCheckoutRequest
import com.paypal.flutter.android.PayPalFlutterApi
import com.paypal.flutter.android.PayPalHostApi
import com.paypal.flutter.android.PayPalWebCheckoutSuccess
import io.flutter.embedding.engine.plugins.FlutterPlugin
import io.flutter.embedding.engine.plugins.activity.ActivityAware
import io.flutter.embedding.engine.plugins.activity.ActivityPluginBinding
import io.flutter.plugin.common.PluginRegistry

private const val URL_SCHEME = "com.paypal.android.flutter"

/** PayPal */
class PaypalFlutterPlugin : FlutterPlugin, ActivityAware, PluginRegistry.NewIntentListener,
    PayPalHostApi {

    private var authState: String? = null
    private var activity: Activity? = null
    private var payPalClient: PayPalWebCheckoutClient? = null
    private var payPalFlutterApi: PayPalFlutterApi? = null
    private var activityPluginBinding: ActivityPluginBinding? = null

    // Ref: https://github.com/gaaclarke/pigeon_plugin_example/blob/master/android/src/main/kotlin/com/example/pigeon_plugin/PigeonPlugin.kt
    override fun onAttachedToEngine(flutterPluginBinding: FlutterPlugin.FlutterPluginBinding) {
        PayPalHostApi.setUp(flutterPluginBinding.binaryMessenger, this)
        payPalFlutterApi = PayPalFlutterApi(flutterPluginBinding.binaryMessenger)
    }

    override fun onDetachedFromEngine(binding: FlutterPlugin.FlutterPluginBinding) {
        PayPalHostApi.setUp(binding.binaryMessenger, null)
        payPalFlutterApi = null
    }

    override fun onAttachedToActivity(binding: ActivityPluginBinding) {
        activityPluginBinding = binding
        binding.addOnNewIntentListener(this)
        activity = binding.activity
    }

    override fun onDetachedFromActivityForConfigChanges() {
        activityPluginBinding?.removeOnNewIntentListener(this)
        activityPluginBinding = null
        activity = null
    }

    override fun onReattachedToActivityForConfigChanges(binding: ActivityPluginBinding) {
        activityPluginBinding = binding
        binding.addOnNewIntentListener(this)
        activity = binding.activity
    }

    override fun onDetachedFromActivity() {
        activityPluginBinding = null
        activity = null
    }

    override fun onNewIntent(intent: Intent): Boolean {
        authState?.let { authState ->
            when (val finishResult = payPalClient?.finishStart(intent, authState)) {
                is PayPalWebCheckoutFinishStartResult.Success -> {
                    // TODO: investigate Event Streams since we dont need the result
                    // Ref: https://github.com/flutter/packages/blob/main/packages/pigeon/example/README.md#event-channel-example
                    val result = finishResult.run { PayPalWebCheckoutSuccess(orderId, payerId) }
                    payPalFlutterApi?.onPayPalResult(result) {
                        // do nothing; we won't need a result
                    }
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
