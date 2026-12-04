import 'package:flutter/widgets.dart';
import '../../motion/app_motion.dart';
import '../forma_theme.dart';

/// Isolated 120fps shimmering skeleton block replacing raw loading spinners.
class FormaShimmerBox extends StatefulWidget {
  const FormaShimmerBox({
    super.key,
    required this.height,
    this.width = double.infinity,
    this.borderRadius = 18,
  });

  final double height;
  final double width;
  final double borderRadius;

  @override
  State<FormaShimmerBox> createState() => _FormaShimmerBoxState();
}

class _FormaShimmerBoxState extends State<FormaShimmerBox>
    with SingleTickerProviderStateMixin {
  late final AnimationController _controller;

  @override
  void initState() {
    super.initState();
    _controller = AnimationController(
      vsync: this,
      duration: const Duration(milliseconds: 1250),
    )..repeat();
  }

  @override
  void dispose() {
    _controller.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final c = context.formaColors;
    final base = c.surfaceVariant;
    final highlight = c.surface;

    return RepaintBoundary(
      child: AnimatedBuilder(
        animation: _controller,
        builder: (context, _) {
          final t = _controller.value * 2.0 - 0.5;
          return Container(
            width: widget.width,
            height: widget.height,
            decoration: BoxDecoration(
              borderRadius: BorderRadius.circular(widget.borderRadius),
              gradient: LinearGradient(
                begin: Alignment(-1.0 + t, -0.2),
                end: Alignment(0.5 + t, 0.2),
                colors: [base, highlight, base],
                stops: const [0.1, 0.5, 0.9],
              ),
            ),
          );
        },
      ),
    );
  }
}

/// Layout-matched shimmer placeholder for TodayScreen initial stream hydration.
class FormaTodaySkeleton extends StatelessWidget {
  const FormaTodaySkeleton({super.key});

  @override
  Widget build(BuildContext context) {
    return const RepaintBoundary(
      child: Padding(
        padding: EdgeInsets.symmetric(horizontal: 20, vertical: 8),
        child: Column(
          children: [
            FormaShimmerBox(height: 76, borderRadius: 20),
            SizedBox(height: 10),
            FormaShimmerBox(height: 76, borderRadius: 20),
            SizedBox(height: 10),
            FormaShimmerBox(height: 76, borderRadius: 20),
          ],
        ),
      ),
    );
  }
}

/// Layout-matched 2-column Bento grid skeleton for HabitsScreen initial load.
class FormaGridSkeleton extends StatelessWidget {
  const FormaGridSkeleton({super.key});

  @override
  Widget build(BuildContext context) {
    return RepaintBoundary(
      child: Padding(
        padding: const EdgeInsets.fromLTRB(20, 8, 20, 12),
        child: GridView.builder(
          shrinkWrap: true,
          physics: const NeverScrollableScrollPhysics(),
          gridDelegate: const SliverGridDelegateWithFixedCrossAxisCount(
            crossAxisCount: 2,
            crossAxisSpacing: 12,
            mainAxisSpacing: 12,
            mainAxisExtent: 178,
          ),
          itemCount: 4,
          itemBuilder: (_, __) => const FormaShimmerBox(
            height: 178,
            borderRadius: 22,
          ),
        ),
      ),
    );
  }
}

/// Smooth cross-fade container transitioning between shimmer skeleton and live UI.
class FormaSkeletonSwitcher extends StatelessWidget {
  const FormaSkeletonSwitcher({
    super.key,
    required this.isLoading,
    required this.skeleton,
    required this.child,
  });

  final bool isLoading;
  final Widget skeleton;
  final Widget child;

  @override
  Widget build(BuildContext context) {
    return AnimatedSwitcher(
      duration: AppMotion.layoutDuration,
      switchInCurve: AppMotion.entranceCurve,
      switchOutCurve: AppMotion.exitCurve,
      child: isLoading
          ? KeyedSubtree(key: const ValueKey('skeleton'), child: skeleton)
          : KeyedSubtree(key: const ValueKey('live'), child: child),
    );
  }
}
