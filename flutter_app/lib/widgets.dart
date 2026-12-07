import 'dart:math';
import 'package:flutter/material.dart';
import 'themes.dart';

String t(String hi, String en, bool english) => english ? en : hi;

class BlobBackground extends StatefulWidget {
  final TkPalette p;
  const BlobBackground({super.key, required this.p});
  @override
  State<BlobBackground> createState() => _BlobBackgroundState();
}

class _BlobBackgroundState extends State<BlobBackground> with SingleTickerProviderStateMixin {
  late final AnimationController _c;
  @override
  void initState() {
    super.initState();
    _c = AnimationController(vsync: this, duration: const Duration(seconds: 14))..repeat();
  }

  @override
  void dispose() {
    _c.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return IgnorePointer(
      child: AnimatedBuilder(
        animation: _c,
        builder: (context, _) {
          final a = _c.value * 2 * pi;
          return Stack(
            children: [
              Positioned(
                left: -60 + 30 * sin(a),
                top: -60,
                child: Container(width: 240, height: 240, decoration: BoxDecoration(
                  shape: BoxShape.circle,
                  gradient: RadialGradient(colors: [Color(0xFF35BDF5).withOpacity(0.30), Colors.transparent]),
                )),
              ),
              Positioned(
                right: -70 + 30 * cos(a),
                bottom: -70,
                child: Container(width: 280, height: 280, decoration: BoxDecoration(
                  shape: BoxShape.circle,
                  gradient: RadialGradient(colors: [Color(0xFF884CFF).withOpacity(0.30), Colors.transparent]),
                )),
              ),
              Positioned(
                right: 60,
                top: 180 + 40 * sin(a + 1),
                child: Container(width: 180, height: 180, decoration: BoxDecoration(
                  shape: BoxShape.circle,
                  gradient: RadialGradient(colors: [Color(0xFFFF49C8).withOpacity(0.22), Colors.transparent]),
                )),
              ),
            ],
          );
        },
      ),
    );
  }
}

class ScanlinesOverlay extends StatelessWidget {
  final TkPalette p;
  const ScanlinesOverlay({super.key, required this.p});
  @override
  Widget build(BuildContext context) {
    if (p == paletteFor(ThemeKind.retro)) {
      return IgnorePointer(
        child: CustomPaint(painter: _ScanPainter(), size: Size.infinite),
      );
    }
    return const SizedBox.shrink();
  }
}

class _ScanPainter extends CustomPainter {
  @override
  void paint(Canvas canvas, Size size) {
    final paint = Paint()..color = Colors.black.withOpacity(0.045);
    const step = 5.0;
    for (var y = 0.0; y < size.height; y += step) {
      canvas.drawRect(Rect.fromLTWH(0, y, size.width, 1), paint);
    }
  }

  @override
  bool shouldRepaint(covariant CustomPainter oldDelegate) => false;
}

class GlassNav extends StatelessWidget {
  final int index;
  final ValueChanged<int> onTap;
  const GlassNav({super.key, required this.index, required this.onTap});
  @override
  Widget build(BuildContext context) {
    final p = paletteFor(ThemeKind.values.firstWhere((e) => true));
    // use current palette from theme
    final scheme = Theme.of(context).colorScheme;
    final items = [
      (Icons.home_rounded, 'Home'),
      (Icons.search_rounded, 'Search'),
      (Icons.favorite_rounded, 'Favs'),
      (Icons.person_rounded, 'Profile'),
    ];
    return Container(
      margin: const EdgeInsets.all(12),
      padding: const EdgeInsets.all(6),
      decoration: BoxDecoration(
        color: Colors.white.withOpacity(0.07),
        borderRadius: BorderRadius.circular(30),
        border: Border.all(color: Colors.white.withOpacity(0.15)),
      ),
      child: Row(
        children: List.generate(items.length, (i) {
          final on = i == index;
          return Expanded(
            child: InkWell(
              onTap: () => onTap(i),
              borderRadius: BorderRadius.circular(22),
              child: AnimatedContainer(
                duration: const Duration(milliseconds: 250),
                curve: Curves.easeOutBack,
                padding: const EdgeInsets.symmetric(vertical: 8),
                decoration: BoxDecoration(
                  gradient: on ? LinearGradient(colors: [Color(0xFF35BDF5), Color(0xFF884CFF)]) : null,
                  borderRadius: BorderRadius.circular(22),
                  boxShadow: on ? [BoxShadow(color: Color(0xFF884CFF).withOpacity(0.45), blurRadius: 14)] : [],
                ),
                child: Column(
                  mainAxisSize: MainAxisSize.min,
                  children: [
                    Icon(items[i].$1, size: 20, color: on ? Colors.white : scheme.onSurface.withOpacity(0.5)),
                    const SizedBox(height: 2),
                    Text(items[i].$2, style: TextStyle(fontSize: 9, fontWeight: FontWeight.w700, color: on ? Colors.white : scheme.onSurface.withOpacity(0.5))),
                  ],
                ),
              ),
            ),
          );
        }),
      ),
    );
  }
}

class GlowButton extends StatelessWidget {
  final String label;
  final IconData icon;
  final VoidCallback onTap;
  final Color? color;
  const GlowButton({super.key, required this.label, required this.icon, required this.onTap, this.color});
  @override
  Widget build(BuildContext context) {
    final p = paletteFor(ThemeKind.values.first);
    final accent = color ?? paletteFor(ThemeKind.y2k).accent;
    return Material(
      color: Colors.transparent,
      child: InkWell(
        onTap: onTap,
        borderRadius: BorderRadius.circular(30),
        child: Ink(
          padding: const EdgeInsets.symmetric(horizontal: 22, vertical: 14),
          decoration: BoxDecoration(
            gradient: LinearGradient(colors: [accent.withOpacity(0.9), accent], begin: Alignment.topCenter, end: Alignment.bottomCenter),
            borderRadius: BorderRadius.circular(30),
            boxShadow: [BoxShadow(color: accent.withOpacity(0.4), blurRadius: 18)],
          ),
          child: Row(mainAxisSize: MainAxisSize.min, children: [
            Icon(icon, size: 18, color: Colors.white),
            const SizedBox(width: 8),
            Text(label, style: const TextStyle(fontWeight: FontWeight.w800, color: Colors.white, fontSize: 14)),
          ]),
        ),
      ),
    );
  }
}

class FeatureTile extends StatelessWidget {
  final dynamic app; // AppItem loose typing to avoid import cycle
  final int colorSeed;
  final VoidCallback onTap;
  const FeatureTile({super.key, required this.app, required this.colorSeed, required this.onTap});
  @override
  Widget build(BuildContext context) {
    final scheme = Theme.of(context).colorScheme;
    final colors = [Color(0xFF35BDF5), Color(0xFF884CFF), Color(0xFFFF49C8), Color(0xFFC9FF38), Color(0xFFFFB035), Color(0xFF2DE0A6)];
    final c = colors[colorSeed % colors.length];
    return Material(
      color: Colors.transparent,
      child: InkWell(
        onTap: onTap,
        borderRadius: BorderRadius.circular(22),
        child: Ink(
          padding: const EdgeInsets.all(14),
          decoration: BoxDecoration(
            color: Colors.white.withOpacity(0.06),
            borderRadius: BorderRadius.circular(22),
            border: Border.all(color: Colors.white.withOpacity(0.12)),
          ),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Container(
                width: 44, height: 44,
                decoration: BoxDecoration(gradient: LinearGradient(colors: [c, scheme.surface]), borderRadius: BorderRadius.circular(13)),
                alignment: Alignment.center,
                child: Text(app.initials(), style: const TextStyle(fontWeight: FontWeight.w900, fontSize: 18, color: Colors.white)),
              ),
              const SizedBox(height: 10),
              Text('${app.name}', maxLines: 1, overflow: TextOverflow.ellipsis, style: const TextStyle(fontWeight: FontWeight.w700, fontSize: 13.5)),
              const SizedBox(height: 2),
              Text('${app.pricing}', style: TextStyle(fontSize: 11, color: scheme.onSurface.withOpacity(0.5))),
            ],
          ),
        ),
      ),
    );
  }
}

class UpdateDialog extends StatelessWidget {
  final String newVersion;
  final List<String> notes;
  final VoidCallback onLater;
  final VoidCallback onDownload;
  final bool english;
  const UpdateDialog({super.key, required this.newVersion, required this.notes, required this.onLater, required this.onDownload, required this.english});

  static List<String> cleanNotes(String raw) {
    return raw.split('\n').map((l) => l.replaceAll('**', '').replaceAll('`', '').trim().replaceFirst(RegExp(r'^[-•*]\s*'), ''))
        .where((l) => l.isNotEmpty).take(8).toList();
  }

  @override
  Widget build(BuildContext context) {
    final p = paletteFor(ThemeKind.y2k);
    return Dialog(
      insetPadding: const EdgeInsets.all(22),
      shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(28)),
      child: Container(
        padding: const EdgeInsets.all(22),
        decoration: BoxDecoration(borderRadius: BorderRadius.circular(28), border: Border.all(color: p.accent, width: 1.5)),
        child: Column(
          mainAxisSize: MainAxisSize.min,
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Row(children: [
              Container(
                width: 48, height: 48,
                decoration: BoxDecoration(gradient: LinearGradient(colors: [Color(0xFF35BDF5), Color(0xFF884CFF), Color(0xFFFF49C8)]), shape: BoxShape.circle),
                alignment: Alignment.center,
                child: const Icon(Icons.rocket_launch_rounded, color: Colors.white),
              ),
              const SizedBox(width: 14),
              Expanded(child: Column(crossAxisAlignment: CrossAxisAlignment.start, children: [
                Text(t('Naya update aaya 🔥', 'New update available 🔥', english), style: const TextStyle(fontSize: 18, fontWeight: FontWeight.w900)),
                const SizedBox(height: 4),
                Row(children: [
                  Container(padding: const EdgeInsets.symmetric(horizontal: 8, vertical: 3), decoration: BoxDecoration(color: Colors.white.withOpacity(0.08), borderRadius: BorderRadius.circular(20)),
                      child: Text('v$newVersion', style: TextStyle(fontSize: 12, fontWeight: FontWeight.w700, color: p.accent))),
                ]),
              ])),
            ]),
            if (notes.isNotEmpty) ...[
              const SizedBox(height: 16),
              Text(t('Is baar kya naya hai', "What's new", english), style: TextStyle(fontWeight: FontWeight.w800, color: p.accent)),
              const SizedBox(height: 8),
              Container(
                width: double.infinity,
                padding: const EdgeInsets.all(12),
                decoration: BoxDecoration(color: p.accent.withOpacity(0.10), borderRadius: BorderRadius.circular(16)),
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: notes.map((n) => Padding(
                        padding: const EdgeInsets.symmetric(vertical: 3),
                        child: Row(crossAxisAlignment: CrossAxisAlignment.start, children: [
                          Container(width: 17, height: 17, decoration: const BoxDecoration(gradient: LinearGradient(colors: [Color(0xFFC9FF38), Color(0xFF7ED957)]), shape: BoxShape.circle),
                              alignment: Alignment.center,
                              child: const Icon(Icons.check_rounded, size: 11, color: Color(0xFF0B0E16))),
                          const SizedBox(width: 8),
                          Expanded(child: Text(n, style: const TextStyle(fontSize: 13))),
                        ]),
                      )).toList(),
                ),
              ),
            ],
            const SizedBox(height: 18),
            SizedBox(width: double.infinity, child: GlowButton(label: t('Update karo', 'Update', english), icon: Icons.download_rounded, onTap: onDownload)),
            const SizedBox(height: 6),
            Center(child: TextButton(onPressed: onLater, child: Text(t('Baad mein', 'Later', english), style: TextStyle(color: p.accent)))),
          ],
        ),
      ),
    );
  }
}
