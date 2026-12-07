import 'package:flutter/material.dart';
import 'package:shared_preferences/shared_preferences.dart';
import 'api.dart';
import 'models.dart';
import 'screens.dart';
import 'themes.dart';
import 'widgets.dart';

const appVersion = '2.0.0';

void main() => runApp(const TkApp());

class TkApp extends StatefulWidget {
  const TkApp({super.key});
  @override
  State<TkApp> createState() => _TkAppState();
}

class _TkAppState extends State<TkApp> {
  ThemeKind _theme = ThemeKind.y2k;
  bool _english = false;

  @override
  void initState() {
    super.initState();
    _loadPrefs();
  }

  Future<void> _loadPrefs() async {
    final p = await SharedPreferences.getInstance();
    setState(() {
      _theme = ThemeKind.values.firstWhere((e) => e.name == (p.getString('theme') ?? ''), orElse: () => ThemeKind.y2k);
      _english = p.getBool('english') ?? false;
    });
  }

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      debugShowCheckedModeBanner: false,
      title: 'Tech Kadak',
      theme: buildTheme(_theme, _english),
      home: Shell(theme: _theme, english: _english,
          onTheme: (k) async { setState(() => _theme = k); (await SharedPreferences.getInstance()).setString('theme', k.name); },
          onEnglish: (v) async { setState(() => _english = v); (await SharedPreferences.getInstance()).setBool('english', v); }),
    );
  }
}

class Shell extends StatefulWidget {
  final ThemeKind theme;
  final bool english;
  final ValueChanged<ThemeKind> onTheme;
  final ValueChanged<bool> onEnglish;
  const Shell({super.key, required this.theme, required this.english, required this.onTheme, required this.onEnglish});
  @override
  State<Shell> createState() => _ShellState();
}

class _ShellState extends State<Shell> {
  int _tab = 0;
  List<AppItem> _apps = [];
  Set<String> _favs = {};
  bool _loaded = false;

  @override
  void initState() {
    super.initState();
    _init();
  }

  Future<void> _init() async {
    final apps = await Api.refreshCatalog();
    final p = await SharedPreferences.getInstance();
    final favs = (p.getStringList('favs') ?? []).toSet();
    setState(() {
      _apps = apps;
      _favs = favs;
      _loaded = true;
    });
    _checkUpdate();
  }

  Future<void> _checkUpdate() async {
    final rel = await Api.latestRelease(appVersion);
    if (rel == null || !mounted) return;
    showDialog(
      context: context,
      barrierDismissible: false,
      builder: (_) => UpdateDialog(
        newVersion: rel.version,
        notes: UpdateDialog.cleanNotes(rel.notes),
        onLater: () => Navigator.pop(context),
        onDownload: () {
          Navigator.pop(context);
          // v2.0.0 preview: open release page (full in-app installer next update)
          // ignore: avoid_print
          print('Open release ${rel.apkUrl}');
        },
        english: widget.english,
      ),
    );
  }

  Future<void> _toggleFav(String slug) async {
    setState(() {
      if (_favs.contains(slug)) { _favs.remove(slug); } else { _favs.add(slug); }
    });
    (await SharedPreferences.getInstance()).setStringList('favs', _favs.toList());
  }

  void _openApp(String slug) {
    final app = _apps.where((a) => a.slug == slug).firstOrNull;
    if (app == null) return;
    showModalBottomSheet(
      context: context,
      isScrollControlled: true,
      backgroundColor: Colors.transparent,
      builder: (_) => Container(
        decoration: BoxDecoration(color: Theme.of(context).colorScheme.surface, borderRadius: const BorderRadius.vertical(top: Radius.circular(28))),
        child: DetailSheet(app: app, english: widget.english, favs: _favs, toggleFav: _toggleFav),
      ),
    );
  }

  @override
  Widget build(BuildContext context) {
    final p = paletteFor(widget.theme);
    return Scaffold(
      body: Stack(children: [
        if (widget.theme == ThemeKind.y2k) BlobBackground(p: p),
        Positioned.fill(
          child: IndexedStack(
            index: _tab,
            children: [
              HomeScreen(apps: _apps, favs: _favs, english: widget.english, openApp: _openApp),
              SearchScreen(apps: _apps, english: widget.english, openApp: _openApp),
              ListView(padding: const EdgeInsets.all(16), children: [
                Text('Favourites', style: const TextStyle(fontSize: 20, fontWeight: FontWeight.w900)),
                const SizedBox(height: 8),
                ..._favs.map((slug) {
                  final a = _apps.where((x) => x.slug == slug).firstOrNull;
                  return a == null ? const SizedBox.shrink() : ListTile(
                    leading: Text(a.initials(), style: const TextStyle(fontWeight: FontWeight.w900)),
                    title: Text(a.name),
                    trailing: IconButton(icon: const Icon(Icons.close_rounded), onPressed: () => _toggleFav(slug)),
                    onTap: () => _openApp(slug),
                  );
                }),
              ]),
              SettingsScreen(theme: widget.theme, english: widget.english, onTheme: widget.onTheme, onEnglish: widget.onEnglish),
            ],
          ),
        ),
        if (widget.theme == ThemeKind.retro) const ScanlinesOverlay(p: paletteFor(ThemeKind.retro)),
      ]),
      bottomNavigationBar: GlassNav(index: _tab, onTap: (i) => setState(() => _tab = i)),
    );
  }
}
