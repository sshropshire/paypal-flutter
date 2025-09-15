import 'package:flutter_test/flutter_test.dart';
import 'package:paypal_flutter/paypal_flutter.dart';
import 'package:paypal_flutter/paypal_flutter_platform_interface.dart';
import 'package:paypal_flutter/paypal_flutter_method_channel.dart';
import 'package:plugin_platform_interface/plugin_platform_interface.dart';

class MockPaypalFlutterPlatform
    with MockPlatformInterfaceMixin
    implements PaypalFlutterPlatform {

  @override
  Future<String?> getPlatformVersion() => Future.value('42');
}

void main() {
  final PaypalFlutterPlatform initialPlatform = PaypalFlutterPlatform.instance;

  test('$MethodChannelPaypalFlutter is the default instance', () {
    expect(initialPlatform, isInstanceOf<MethodChannelPaypalFlutter>());
  });

  test('getPlatformVersion', () async {
    PaypalFlutter paypalFlutterPlugin = PaypalFlutter();
    MockPaypalFlutterPlatform fakePlatform = MockPaypalFlutterPlatform();
    PaypalFlutterPlatform.instance = fakePlatform;

    expect(await paypalFlutterPlugin.getPlatformVersion(), '42');
  });
}
