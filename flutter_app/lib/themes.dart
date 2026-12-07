import 'package:flutter/material.dart';

enum ThemeKind { amoled, dark, light, retro, y2k }

class TkPalette {
  final Color bg, surface, surface2, line, text, muted, dim, accent, onAccent;
  const TkPalette({
    required this.bg,
    required this.surface,
    required this.surface2,
    required this.line,
    required this.text,
    required this.muted,
    required this.dim,
    required this.accent,
    required this.onAccent,
  });
}

const lime = Color(0xFF9BFF2E);

TkPalette paletteFor(ThemeKind k) {
  switch (k) {
    case ThemeKind.amoled:
      return const TkPalette(bg: Color(0xFF000000), surface: Color(0xFF0E0E0E), surface2: Color(0xFF1A1A1A), line: Color(0xFF282828), text: Colors.white, muted: Color(0xFFA3A3A3), dim: Color(0xFF6B6B6B), accent: lime, onAccent: Color(0xFF0A0A0A));
    case ThemeKind.dark:
      return const TkPalette(bg: Color(0xFF141614), surface: Color(0xFF1D201D), surface2: Color(0xFF272A27), line: Color(0xFF353935), text: Colors.white, muted: Color(0xFFADB2AD), dim: Color(0xFF7A7F7A), accent: lime, onAccent: Color(0xFF0A0A0A));
    case ThemeKind.light:
      return const TkPalette(bg: Color(0xFFF5F6F1), surface: Colors.white, surface2: Color(0xFFEAECE4), line: Color(0xFFD6D9CE), text: Color(0xFF0A0A0A), muted: Color(0xFF52574D), dim: Color(0xFF878C80), accent: lime, onAccent: Color(0xFF0A0A0A));
    case ThemeKind.retro:
      return const TkPalette(bg: Color(0xFF080B2B), surface: Color(0xFF1A1F55), surface2: Color(0xFF35216D), line: Color(0xFFFF7628), text: Color(0xFFF5E6C5), muted: Color(0xFFB9A9D9), dim: Color(0xFF8E7FC0), accent: Color(0xFFFF7628), onAccent: Color(0xFF0A0A0A));
    case ThemeKind.y2k:
      return const TkPalette(bg: Color(0xFF11121A), surface: Color(0xFF1B1D2A), surface2: Color(0xFF282B3E), line: Color(0xFF884CFF), text: Color(0xFFF5F7FF), muted: Color(0xFFC7B5FF), dim: Color(0xFF7E84A8), accent: Color(0xFF35BDF5), onAccent: Colors.white);
  }
}

ThemeData buildTheme(ThemeKind k, bool english) {
  final p = paletteFor(k);
  final dark = k != ThemeKind.light;
  final shape = switch (k) {
    ThemeKind.retro => RoundedRectangleBorder(borderRadius: BorderRadius.circular(4)),
    ThemeKind.y2k => RoundedRectangleBorder(borderRadius: BorderRadius.circular(24)),
    _ => RoundedRectangleBorder(borderRadius: BorderRadius.circular(16)),
  };
  final base = dark ? ThemeData.dark() : ThemeData.light();
  return base.copyWith(
    brightness: dark ? Brightness.dark : Brightness.light,
    scaffoldBackgroundColor: p.bg,
    canvasColor: p.bg,
    colorScheme: ColorScheme(
      brightness: dark ? Brightness.dark : Brightness.light,
      primary: p.accent,
      onPrimary: p.onAccent,
      secondary: p.accent,
      onSecondary: p.onAccent,
      error: const Color(0xFFFF5A4E),
      onError: Colors.white,
      surface: base.colorScheme.surface,
      onSurface: p.text,
      background: p.bg,
      onBackground: p.text,
    ),
    cardTheme: CardThemeData(shape: shape, color: p.surface),
    dialogTheme: DialogThemeData(backgroundColor: p.surface, shape: shape),
    bottomSheetTheme: BottomSheetThemeData(backgroundColor: p.surface, shape: shape),
    appBarTheme: AppBarTheme(backgroundColor: p.bg, foregroundColor: p.text, elevation: 0),
    textTheme: base.textTheme.copyWith(
      headlineMedium: TextStyle(fontSize: 24, fontWeight: FontWeight.w900, color: p.text,
          letterSpacing: k == ThemeKind.retro ? 1.2 : 0, fontFamily: k == ThemeKind.retro ? 'monospace' : null),
      titleLarge: TextStyle(fontSize: 18, fontWeight: FontWeight.w800, color: p.text),
      titleMedium: TextStyle(fontSize: 16, fontWeight: FontWeight.w700, color: p.text),
      bodyMedium: TextStyle(fontSize: 14, color: p.text),
      bodySmall: TextStyle(fontSize: 12, color: p.muted),
      labelLarge: TextStyle(fontSize: 14, fontWeight: FontWeight.w700, color: p.text),
    ),
  );
}
