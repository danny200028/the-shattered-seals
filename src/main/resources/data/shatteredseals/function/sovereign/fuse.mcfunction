# Shattered Sovereign: consume six verified Ascended relics and one Sovereign Essence.
# The world guard is checked and set before inventory is consumed.
execute if score #forged ss_sov_world matches 1 run tellraw @s {"text":"The Shattered Sovereign has already been forged in this world.","color":"red"}
execute unless score #forged ss_sov_world matches 1 run function shatteredseals:sovereign/fuse_validate
