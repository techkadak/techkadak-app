import 'dart:convert';
import 'package:flutter/services.dart' show rootBundle;
import 'package:http/http.dart' as http;
import 'models.dart';

class Api {
  static const siteBase = 'https://techkadak.github.io';
  static const owner = 'techkadak';
  static const repo = 'techkadak-app';

  static Future<List<AppItem>> loadCatalog() async {
    try {
      final txt = await rootBundle.loadString('assets/apps.json');
      return parseCatalog(txt);
    } catch (_) {
      return const [];
    }
  }

  static Future<List<AppItem>> refreshCatalog() async {
    try {
      final r = await http.get(Uri.parse('$siteBase/apps.json'))
          .timeout(const Duration(seconds: 12));
      if (r.statusCode == 200) return parseCatalog(r.body);
    } catch (_) {}
    return loadCatalog();
  }

  static List<AppItem> parseCatalog(String txt) {
    try {
      final map = jsonDecode(txt) as Map<String, dynamic>;
      final list = map['apps'] as List? ?? [];
      return list.map((e) => AppItem.fromJson(e as Map<String, dynamic>)).toList();
    } catch (_) {
      return const [];
    }
  }

  /// GitHub API pehle, fallback raw current.json (rate-limit safe).
  static Future<ReleaseInfo?> latestRelease(String currentVersion) async {
    try {
      final r = await http.get(
        Uri.parse('https://api.github.com/repos/$owner/$repo/releases/latest'),
        headers: {'User-Agent': 'TechKadakApp (Flutter)', 'Accept': 'application/vnd.github+json'},
      ).timeout(const Duration(seconds: 12));
      if (r.statusCode == 200) {
        final o = jsonDecode(r.body) as Map<String, dynamic>;
        final tag = (o['tag_name'] as String? ?? '').replaceFirst('v', '');
        final body = (o['body'] as String? ?? '').trim();
        final assets = o['assets'] as List? ?? [];
        for (final a in assets) {
          final aMap = a as Map<String, dynamic>;
          final url = aMap['browser_download_url'] as String? ?? '';
          if (url.endsWith('.apk')) {
            if (_newer(tag, currentVersion)) return ReleaseInfo(tag, body, url);
            return null;
          }
        }
      }
    } catch (_) {}
    try {
      final r = await http.get(Uri.parse('https://raw.githubusercontent.com/$owner/$repo/main/releases/current.json'))
          .timeout(const Duration(seconds: 12));
      if (r.statusCode == 200) {
        final o = jsonDecode(r.body) as Map<String, dynamic>;
        final v = (o['version'] as String? ?? '').replaceFirst('v', '');
        final url = o['apkUrl'] as String? ?? '';
        if (_newer(v, currentVersion) && url.startsWith('https://')) {
          return ReleaseInfo(v, o['notes'] as String? ?? '', url);
        }
      }
    } catch (_) {}
    return null;
  }

  static bool _newer(String a, String b) {
    List<int> parts(String s) => s
        .replaceAll(RegExp(r'[^0-9.]'), '')
        .split('.')
        .map((e) => int.tryParse(e) ?? 0)
        .toList();
    final A = parts(a), B = parts(b);
    final n = A.length > B.length ? A.length : B.length;
    for (var i = 0; i < n; i++) {
      final x = i < A.length ? A[i] : 0;
      final y = i < B.length ? B[i] : 0;
      if (x != y) return x > y;
    }
    return false;
  }
}
