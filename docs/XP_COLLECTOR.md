# Chunk XP Collector

The Chunk XP Collector is a craftable block that banks vanilla XP orbs from the chunk where it is placed.

## How it works

- Every 20 game ticks, while its chunk is loaded, it scans that chunk's full 16x16 horizontal footprint from the world's minimum to maximum build height.
- It only absorbs XP orbs inside that exact chunk. It does not pull from neighbouring chunks or force-load chunks.
- Stored XP is measured in XP points and persists with the placed block.
- Storage is capped at 10,000 XP points. If an orb is too large to fit in the remaining capacity, that orb stays in the world.
- Right-click with an empty hand to withdraw the complete stored balance. The collector releases normal XP orbs at the player's position, preserving vanilla pickup and Mending behaviour.
- Breaking the collector releases all banked XP back into the world as normal XP orbs before the block drops.
- The collector does not generate XP. It only stores XP orbs that already exist.

## Crafting

Use four amethyst shards, one emerald, two redstone dust, one hopper and two gold ingots in the shaped recipe shown by JEI. The recipe book unlocks when the player obtains an amethyst shard.

## Verification

The NeoForge GameTests cover automatic collection at the far edge of the chunk, horizontal chunk boundaries, capacity overflow, exact withdrawal, block-entity save/reload and recovery of stored XP when the block is broken. Manual client playtesting is still required for recipe-book visibility, placement, interaction feedback and save/reload in a normal world.
