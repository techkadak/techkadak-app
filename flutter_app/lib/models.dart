class AppLink {
  final String label;
  final String url;
  AppLink(this.label, this.url);
  factory AppLink.fromJson(Map<String, dynamic> j) =>
      AppLink(j['label'] as String? ?? '', j['url'] as String? ?? '');
}

class AppItem {
  final String slug, name, what, pricing, priceNote, platforms;
  final List<String> categories;
  final List<AppLink> links;
  AppItem({
    required this.slug,
    required this.name,
    required this.what,
    required this.pricing,
    required this.priceNote,
    required this.platforms,
    required this.categories,
    required this.links,
  });

  factory AppItem.fromJson(Map<String, dynamic> j) => AppItem(
        slug: j['slug'] as String? ?? '',
        name: j['name'] as String? ?? '',
        what: j['what'] as String? ?? '',
        pricing: j['pricing'] as String? ?? 'Free',
        priceNote: j['priceNote'] as String? ?? '',
        platforms: j['platforms'] as String? ?? '',
        categories: (j['category'] as List?)
                ?.map((e) => e.toString())
                .toList() ??
            const [],
        links: (j['links'] as List?)
                ?.map((e) => AppLink.fromJson(e as Map<String, dynamic>))
                .toList() ??
            const [],
      );

  String initials() {
    final parts = name.trim().split(RegExp(r'\s+'));
    final s = parts.take(2).map((p) => p.isNotEmpty ? p[0] : '').join();
    return s.isEmpty ? '?' : s.toUpperCase();
  }
}

class ReleaseInfo {
  final String version;
  final String notes;
  final String apkUrl;
  ReleaseInfo(this.version, this.notes, this.apkUrl);
}
