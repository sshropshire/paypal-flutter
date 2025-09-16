import 'package:flutter/foundation.dart';
import 'package:flutter/services.dart';

import 'paypal_flutter_platform_interface.dart';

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
  void configure(String clientId) {
    methodChannel.invokeMethod<void>('configure', {'CLIENT_ID': clientId});
  }

  @override
  void launchPayPal() {
    methodChannel.invokeMethod<void>('launchPayPal');
  }
}
