scoreboard players set @s ss_sov1 0
scoreboard players set @s ss_sov2 0
scoreboard players set @s ss_sov3 0
scoreboard players set @s ss_sov4 0
scoreboard players set @s ss_sov5 0
scoreboard players set @s ss_sov6 0
scoreboard players set @s ss_sovess 0
execute store result score @s ss_sov1 run clear @s minecraft:netherite_sword[minecraft:custom_data~{ss_weapon:"emberbound",ss_tier:"ascended"}] 0
execute store result score @s ss_sov2 run clear @s minecraft:netherite_sword[minecraft:custom_data~{ss_weapon:"kings_fang",ss_tier:"ascended"}] 0
execute store result score @s ss_sov3 run clear @s minecraft:netherite_sword[minecraft:custom_data~{ss_weapon:"wardens_oath",ss_tier:"ascended"}] 0
execute store result score @s ss_sov4 run clear @s minecraft:netherite_sword[minecraft:custom_data~{ss_weapon:"starfall",ss_tier:"ascended"}] 0
execute store result score @s ss_sov5 run clear @s minecraft:netherite_sword[minecraft:custom_data~{ss_weapon:"gravekeeper",ss_tier:"ascended"}] 0
execute store result score @s ss_sov6 run clear @s minecraft:netherite_sword[minecraft:custom_data~{ss_weapon:"kings_bane",ss_tier:"ascended"}] 0
execute store result score @s ss_sovess run clear @s shatteredseals:sovereign_essence 0
scoreboard players set @s ss_upok 0
execute if score @s ss_sov1 matches 1.. if score @s ss_sov2 matches 1.. if score @s ss_sov3 matches 1.. if score @s ss_sov4 matches 1.. if score @s ss_sov5 matches 1.. if score @s ss_sov6 matches 1.. if score @s ss_sovess matches 1.. run scoreboard players set @s ss_upok 1
execute if score @s ss_upok matches 1 run function shatteredseals:sovereign/fuse_commit
execute unless score @s ss_upok matches 1 run tellraw @s {"text":"Fusion failed: bring all six Ascended legendary swords and one Sovereign Essence. Nothing was consumed.","color":"red"}
execute unless score @s ss_sov1 matches 1.. if score @s ss_sov2 matches 1.. if score @s ss_sov3 matches 1.. if score @s ss_sov4 matches 1.. if score @s ss_sov5 matches 1.. if score @s ss_sov6 matches 1.. if score @s ss_sovess matches 1.. run tellraw @s {"text":"Fusion failed: bring all six Ascended legendary swords and one Sovereign Essence. Nothing was consumed.","color":"red"}
