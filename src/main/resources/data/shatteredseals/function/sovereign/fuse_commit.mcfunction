scoreboard players set #forged ss_sov_world 1
clear @s minecraft:netherite_sword[minecraft:custom_data~{ss_weapon:"emberbound",ss_tier:"ascended"}] 1
clear @s minecraft:netherite_sword[minecraft:custom_data~{ss_weapon:"kings_fang",ss_tier:"ascended"}] 1
clear @s minecraft:netherite_sword[minecraft:custom_data~{ss_weapon:"wardens_oath",ss_tier:"ascended"}] 1
clear @s minecraft:netherite_sword[minecraft:custom_data~{ss_weapon:"starfall",ss_tier:"ascended"}] 1
clear @s minecraft:netherite_sword[minecraft:custom_data~{ss_weapon:"gravekeeper",ss_tier:"ascended"}] 1
clear @s minecraft:netherite_sword[minecraft:custom_data~{ss_weapon:"kings_bane",ss_tier:"ascended"}] 1
clear @s shatteredseals:sovereign_essence 1
give @s minecraft:netherite_sword[item_name='{"text":"Shattered Sovereign","color":"light_purple","bold":true,"italic":false}',lore=['{"text":"The convergence of six Ascended relics","color":"dark_purple","italic":false}','{"text":"Sovereign Forge I","color":"gold","italic":false}','{"text":"Six inherited legendary abilities","color":"gray","italic":false}'],custom_model_data=1210,enchantments={levels:{"minecraft:sharpness":7,"minecraft:smite":7,"minecraft:fire_aspect":4,"minecraft:knockback":4}},custom_data={ss_weapon:"shattered_sovereign",ss_tier:"dormant",ss_sov_level:1}] 1
tellraw @s {"text":"THE SHATTERED SOVEREIGN HAS BEEN FORGED! Six relics become one. The fusion is unique to this world.","color":"light_purple","bold":true}
playsound minecraft:ui.toast.challenge_complete player @s ~ ~ ~ 1 0.7
