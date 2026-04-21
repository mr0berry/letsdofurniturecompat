This build combines:
1) direct Create registry registration for movement + interaction
2) a Mixin into Contraption

Verified blocker in Create 6.0.9:
- Contraption.moveBlock only calls moveSeat(...) for blocks instanceof SeatBlock
- Contraption.addPassengersToWorld only restores passengers to blocks instanceof SeatBlock

This patch adds furniture:* chairs/benches/pouffes/sofas to those two flows.

in libs install letsdofurniture.jar