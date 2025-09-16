import 'package:flutter/foundation.dart';
import 'package:flutter/services.dart';
import 'package:paypal_flutter/paypal_flutter.dart';

import 'paypal_flutter_platform_interface.dart';
import 'paypal_web_checkout_request.dart';

/// An implementation of [PaypalFlutterPlatform] that uses method channels.
class MethodChannelPaypalFlutter extends PaypalFlutterPlatform {
  /// The method channel used to interact with the native platform.
  @visibleForTesting
  final methodChannel = const MethodChannel('paypal_flutter');

  @override
  Future<String?> getPlatformVersion() async {
    final version = await methodChannel.invokeMethod<String>(
      'getPlatformVersion',
    );
    return version;
  }

  @override
  Future<void> configure(String clientId) {
    return methodChannel.invokeMethod<void>('configure', {
      'CLIENT_ID': clientId,
    });
  }

  @override
  Future<void> launchPayPal(PayPalWebCheckoutRequest request) {
    return methodChannel.invokeMethod<void>('launchPayPal', {
      'ORDER_ID': request.orderId,
    });
  }

  @override
  void setListener(void Function(String value) callback) {
    methodChannel.setMethodCallHandler((call) async {
      final method = call.method;
      callback(method);
    });
  }
}
