import 'package:plugin_platform_interface/plugin_platform_interface.dart';

import 'paypal_flutter_method_channel.dart';
import 'paypal_web_checkout_request.dart';

abstract class PaypalFlutterPlatform extends PlatformInterface {
  /// Constructs a PaypalFlutterPlatform.
  PaypalFlutterPlatform() : super(token: _token);

  static final Object _token = Object();

  static PaypalFlutterPlatform _instance = MethodChannelPaypalFlutter();

  /// The default instance of [PaypalFlutterPlatform] to use.
  ///
  /// Defaults to [MethodChannelPaypalFlutter].
  static PaypalFlutterPlatform get instance => _instance;

  /// Platform-specific implementations should set this with their own
  /// platform-specific class that extends [PaypalFlutterPlatform] when
  /// they register themselves.
  static set instance(PaypalFlutterPlatform instance) {
    PlatformInterface.verifyToken(instance, _token);
    _instance = instance;
  }

  Future<void> configure(String clientId) {
    throw UnimplementedError('configure() has not been implemented.');
  }

  Future<void> launchPayPal(PayPalWebCheckoutRequest request) {
    throw UnimplementedError('launchPayPal() has not been implemented.');
  }

  Future<String?> getPlatformVersion() {
    throw UnimplementedError('platformVersion() has not been implemented.');
  }

  void setListener(void Function(String value) callback) {
    throw UnimplementedError('setListener() has not been implemented.');
  }
}
