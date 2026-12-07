import 'package:flutter/material.dart';
import 'package:url_launcher/url_launcher.dart';
import 'models.dart';
import 'themes.dart';
import 'widgets.dart';

class HomeScreen extends StatelessWidget {
  final List<AppItem> apps;
  final Set<String> favs;
  final bool english;
  final void Function(String) openApp;
  const HomeScreen({super.key, required this.apps, required this.favs, required this.english, required this.openApp});

  @override
  Widget build(BuildContext context) {
    final p = paletteFor(ThemeKind.y2k);
    final featured = apps.isNotEmpty ? apps.first : null;
    final grid = apps.length > 1 ? apps.sublist(1, min(apps.length, 13)) : <AppItem>[];
    return CustomScrollView(
      slivers: [
        SliverPadding(
          padding: const EdgeInsets.fromLTRB(16, 8, 16, 0),
          sliver: SliverToBoxAdapter(
            child: featured == null
                ? const Center(child: Padding(padding: EdgeInsets.all(40), child: Text('Loading apps…')))
                : _Hero(featured, p, () => openApp(featured.slug), english),
          ),
        ),
        SliverPadding(
          padding: const EdgeInsets.fromLTRB(16, 14, 16, 90),
          sliver: SliverGrid(
            gridDelegate: const SliverGridDelegateWithFixedCrossAxisCount(crossAxisCount: 2, mainAxisSpacing: 12, crossAxisSpacing: 12, childAspectRatio: 0.92),
            delegate: SliverChildBuilderDelegate(
              (context, i) => FeatureTile(app: grid[i], colorSeed: i, onTap: () => openApp(grid[i].slug)),
              childCount: grid.length,
            ),
          ),
        ),
      ],
    );
  }
}

class _Hero extends StatelessWidget {
  final AppItem app;
  final TkPalette p;
  final VoidCallback onTap;
  final bool english;
  const _Hero(this.app, this.p, this.onTap, this.english);
  @override
  Widget build(BuildContext context) {
    return Container(
      padding: const EdgeInsets.all(20),
      decoration: BoxDecoration(
        borderRadius: BorderRadius.circular(28),
        gradient: LinearGradient(colors: [Color(0xFF35BDF5).withOpacity(0.25), Color(0xFF884CFF).withOpacity(0.20), Color(0xFFFF49C8).withOpacity(0.16)]),
        border: Border.all(color: Colors.white.withOpacity(0.14)),
      ),
      child: Column(crossAxisAlignment: CrossAxisAlignment.start, children: [
        Text(t('⚡ AAJ KA APP', '⚡ APP OF THE DAY', english), style: TextStyle(color: Color(0xFFC9FF38), fontWeight: FontWeight.w800, fontSize: 12, letterSpacing: 1.5)),
        const SizedBox(height: 8),
        Text(app.name, style: const TextStyle(fontSize: 24, fontWeight: FontWeight.w900)),
        const SizedBox(height: 6),
        Text(app.what, style: TextStyle(fontSize: 12.5, color: p.muted)),
        const SizedBox(height: 16),
        GlowButton(label: t('Dekho', 'Open', english), icon: Icons.arrow_forward_rounded, onTap: onTap),
      ]),
    );
  }
}

class SearchScreen extends StatefulWidget {
  final List<AppItem> apps;
  final bool english;
  final void Function(String) openApp;
  const SearchScreen({super.key, required this.apps, required this.english, required this.openApp});

  @override
  State<SearchScreen> createState() => _SearchScreenState();
}

class _SearchScreenState extends State<SearchScreen> {
  String q = '';
  final _c = TextEditingController();

  @override
  void dispose() {
    _c.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return Column(children: [
      Padding(
        padding: const EdgeInsets.fromLTRB(16, 12, 16, 8),
        child: TextField(
          controller: _c,
          onChanged: (v) => setState(() => q = v),
          decoration: InputDecoration(
            hintText: 'App ka naam, kaam ya paid app…',
            prefixIcon: const Icon(Icons.search_rounded),
            suffixIcon: q.isNotEmpty ? IconButton(icon: const Icon(Icons.close_rounded), onPressed: () => setState(() { _c.clear(); q = ''; })) : null,
            filled: true,
            fillColor: Colors.white.withOpacity(0.06),
            border: OutlineInputBorder(borderRadius: BorderRadius.circular(26), borderSide: BorderSide.none),
          ),
        ),
      ),
      Expanded(
        child: _Results(query: q.toLowerCase(), apps: widget.apps, english: widget.english, openApp: widget.openApp),
      ),
    ]);
  }
}

class _Results extends StatelessWidget {
  final String query;
  final List<AppItem> apps;
  final bool english;
  final void Function(String) openApp;
  const _Results({required this.query, required this.apps, required this.english, required this.openApp});

  @override
  Widget build(BuildContext context) {
    final filtered = apps.where((a) => query.isEmpty || a.name.toLowerCase().contains(query) || a.what.toLowerCase().contains(query)).toList();
    return ListView.builder(
      padding: const EdgeInsets.all(12),
      itemCount: filtered.length,
      itemBuilder: (context, i) {
        final a = filtered[i];
        return ListTile(
          onTap: () => openApp(a.slug),
          leading: Container(width: 40, height: 40, decoration: BoxDecoration(gradient: LinearGradient(colors: [Color(0xFF35BDF5), Color(0xFF884CFF)]), borderRadius: BorderRadius.circular(12)),
              alignment: Alignment.center, child: Text(a.initials(), style: const TextStyle(fontWeight: FontWeight.w900, color: Colors.white))),
          title: Text(a.name, style: const TextStyle(fontWeight: FontWeight.w700)),
          subtitle: Text(a.pricing, style: const TextStyle(fontSize: 11)),
        );
      },
    );
  }
}

class DetailSheet extends StatelessWidget {
  final AppItem app;
  final bool english;
  final Set<String> favs;
  final void Function(String) toggleFav;
  const DetailSheet({super.key, required this.app, required this.english, required this.favs, required this.toggleFav});

  @override
  Widget build(BuildContext context) {
    final p = paletteFor(ThemeKind.y2k);
    final isFav = favs.contains(app.slug);
    return SafeArea(
      child: Padding(
        padding: const EdgeInsets.all(20),
        child: Column(mainAxisSize: MainAxisSize.min, crossAxisAlignment: CrossAxisAlignment.start, children: [
          Row(children: [
            Container(width: 64, height: 64, decoration: BoxDecoration(gradient: LinearGradient(colors: [p.accent, Color(0xFF884CFF)]), borderRadius: BorderRadius.circular(18)),
                alignment: Alignment.center, child: Text(app.initials(), style: const TextStyle(fontSize: 26, fontWeight: FontWeight.w900, color: Colors.white))),
            const SizedBox(width: 14),
            Expanded(child: Column(crossAxisAlignment: CrossAxisAlignment.start, children: [
              Text(app.name, style: const TextStyle(fontSize: 20, fontWeight: FontWeight.w900)),
              const SizedBox(height: 4),
              Text('${app.pricing} • ${app.platforms}', style: TextStyle(color: p.muted, fontSize: 12)),
            ])),
            IconButton(icon: Icon(isFav ? Icons.favorite_rounded : Icons.favorite_border_rounded, color: isFav ? Color(0xFFFF49C8) : null),
                onPressed: () => toggleFav(app.slug)),
          ]),
          const SizedBox(height: 14),
          Text(app.what, style: const TextStyle(fontSize: 14, height: 1.4)),
          if (app.priceNote.isNotEmpty) ...[
            const SizedBox(height: 8),
            Text(app.priceNote, style: TextStyle(fontSize: 12, color: p.muted)),
          ],
          const SizedBox(height: 18),
          ...app.links.map((l) => Padding(
                padding: const EdgeInsets.only(bottom: 8),
                child: GlowButton(label: '${l.label} →', icon: Icons.open_in_new_rounded, onTap: () => launchUrl(Uri.parse(l.url), mode: LaunchMode.externalApplication)),
              )),
        ]),
      ),
    );
  }
}

class SettingsScreen extends StatelessWidget {
  final ThemeKind theme;
  final bool english;
  final ValueChanged<ThemeKind> onTheme;
  final ValueChanged<bool> onEnglish;
  const SettingsScreen({super.key, required this.theme, required this.english, required this.onTheme, required this.onEnglish});

  @override
  Widget build(BuildContext context) {
    return ListView(
      padding: const EdgeInsets.fromLTRB(16, 12, 16, 90),
      children: [
        Text(t('Theme', 'Theme', english), style: const TextStyle(fontWeight: FontWeight.w800, fontSize: 16)),
        const SizedBox(height: 8),
        ...ThemeKind.values.map((k) => RadioListTile<ThemeKind>(
              value: k,
              groupValue: theme,
              onChanged: (v) => v != null ? onTheme(v) : null,
              title: Text(k.name.toUpperCase()),
            )),
        const Divider(),
        SwitchListTile(
          title: Text(t('English', 'Hinglish', english)),
          value: english,
          onChanged: onEnglish,
        ),
      ],
    );
  }
}

int min(int a, int b) => a < b ? a : b;
