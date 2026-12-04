
## Test Baseline

**Total Number of Tests:** 14/14

| Folder/Package | Stmt/Line Coverage | Branch Coverage |
|---|---|---|
| app | 0.0% | 0.0% |
| combat | 31.31% | 14.15% |
| effect | 62.12% | 38.60% |
| engine | 30.65% | 16.90% |
| entity | 32.12% | 8.25% |
| gen | 51.16% | 40.62% |
| item | 38.01% | 21.59% |
| persist | 19.92% | 14.13% |
| progression | 50.0% | 18.57% |
| quest | 17.83% | 7.52% |
| ui | 0.0% | 0.0% |
| util | 80.52% | 63.89% |
| world | 72.29% | 54.26% |

## Mutation Baseline

### Per-Package Mutation Baseline
**Total Number of Mutants Covered:** 442/5199

| Folder/Package | Total Mutants | Killed Mutants | Surviving Mutants |
|---|---|---|---|
| app | 90 | 0 | 90 |
| combat | 98 | 18 | 80 |
| effect | 70 | 21 | 49 |
| engine | 797 | 92 | 705 |
| entity | 536 | 31 | 505 |
| gen | 449 | 23 | 426 |
| item | 331 | 42 | 289 |
| persist | 124 | 23 | 101 |
| progression | 88 | 1 | 87 |
| quest | 181 | 1 | 180 |
| ui (excluding audio) | 1723 | 0 | 1723 |
| ui.audio | 161 | 0 | 161 |
| util | 80 | 24 | 56 |
| world | 471 | 166 | 305 |

### Per-Class Mutation Baseline
**app**
| Class Name | Total Mutants | Killed Mutants | Surviving Mutants |
|---|---|---|---|
| HallsApp | 62 | 0 | 62 |
| Launcher | 1 | 0 | 1 |
| ReplayTool | 27 | 0 | 27 |

**combat**
| Class Name | Total Mutants | Killed Mutants | Surviving Mutants |
|---|---|---|---|
| AttackProfile | 7 | 3 | 4 |
| AttackResult | 1 | 0 | 1 |
| Combat | 53 | 0 | 53 |
| CombatResolver | 35 | 14 | 21 |
| DamageType | 2 | 1 | 1 |

**effect**
| Class Name | Total Mutants | Killed Mutants | Surviving Mutants |
|---|---|---|---|
| EffectManager | 53 | 16 | 37 |
| EffectType | 6 | 1 | 5 |
| StatusEffect | 11 | 4 | 7 |

**engine**
| Class Name | Total Mutants | Killed Mutants | Surviving Mutants |
|---|---|---|---|
| Actor | 3 | 2 | 1 |
| AsciiRenderer | 17 | 1 | 16 |
| CloseDoorCommand | 17 | 0 | 17 |
| CommandCodec | 7 | 4 | 3 |
| CommandResult | 8 | 4 | 4 |
| Difficulty | 11 | 0 | 11 |
| DropCommand | 12 | 0 | 12 |
| EventBus | 4 | 0 | 4 |
| Examiner | 33 | 0 | 33 |
| FloorContents | 29 | 1 | 28 |
| FloorSource | 3 | 0 | 3 |
| GameSession | 231 | 33 | 198 |
| Hazards | 33 | 1 | 32 |
| MessageLog | 21 | 3 | 18 |
| MoveCommand | 59 | 15 | 44 |
| PickUpCommand | 15 | 0 | 15 |
| RunStats | 18 | 0 | 18 |
| SearchCommand | 3 | 2 | 1 |
| StairsCommand | 31 | 0 | 31 |
| ThrowCommand | 21 | 0 | 21 |
| Traps | 46 | 1 | 45 |
| TurnScheduler | 42 | 17 | 25 |
| UseItemCommand | 105 | 6 | 99 |
| WaitCommand | 2 | 2 | 0 |
| WandZapper | 26 | 0 | 26 |

**entity**
| Class Name | Total Mutants | Killed Mutants | Surviving Mutants |
|---|---|---|---|
| BossAi | 33 | 0 | 33 |
| Companion | 26 | 0 | 26 |
| CompanionAi | 40 | 0 | 40 |
| Creature | 57 | 15 | 42 |
| Monster | 38 | 6 | 32 |
| MonsterAbilities | 31 | 0 | 31 |
| MonsterAi | 141 | 0 | 141 |
| MonsterType | 25 | 4 | 21 |
| Npc | 13 | 0 | 13 |
| Player | 132 | 6 | 126 |

**gen**
| Class Name | Total Mutants | Killed Mutants | Surviving Mutants |
|---|---|---|---|
| CorridorCarver | 51 | 8 | 43 |
| DungeonGenerator | 29 | 2 | 27 |
| FixedFloorSource | 8 | 5 | 3 |
| FloorValidator | 32 | 0 | 32 |
| GameFactory | 4 | 1 | 3 |
| LootPlacer | 33 | 0 | 33 |
| MonsterPopulator | 37 | 0 | 37 |
| ProceduralFloorSource | 30 | 2 | 28 |
| ResidentPlacer | 26 | 0 | 26 |
| RoomDecorator | 131 | 1 | 130 |
| RoomPlacer | 19 | 4 | 15 |
| TrapPlacer | 35 | 0 | 35 |
| TutorialFloorSource | 14 | 0 | 14 |

**item**
| Class Name | Total Mutants | Killed Mutants | Surviving Mutants |
|---|---|---|---|
| Armor | 15 | 0 | 15 |
| EquippableItem | 16 | 0 | 16 |
| Food | 13 | 2 | 11 |
| Gold | 7 | 0 | 7 |
| Identification | 32 | 7 | 25 |
| Inventory | 52 | 23 | 29 |
| Item | 25 | 5 | 20 |
| ItemCategory | 2 | 0 | 2 |
| ItemGenerator | 50 | 0 | 50 |
| KeyItem | 12 | 0 | 12 |
| Potion | 16 | 5 | 11 |
| QuestItem | 14 | 0 | 14 |
| Scroll | 14 | 0 | 14 |
| ThrownWeapon | 14 | 0 | 14 |
| Wand | 29 | 0 | 29 |
| Weapon | 20 | 0 | 20 |

**persist**
| Class Name | Total Mutants | Killed Mutants | Surviving Mutants |
|---|---|---|---|
| HighScoreTable | 22 | 5 | 17 |
| LifetimeStats | 57 | 0 | 57 |
| ReplayRunner | 5 | 5 | 0 |
| RunRecord | 14 | 13 | 1 |
| SaveStore | 26 | 0 | 26 |

**progression**
| Class Name | Total Mutants | Killed Mutants | Surviving Mutants |
|---|---|---|---|
| Achievement | 2 | 0 | 2 |
| AchievementTracker | 46 | 1 | 45 |
| Experience | 17 | 0 | 17 |
| Perk | 2 | 0 | 2 |
| ScoreCalculator | 21 | 0 | 21 |

**quest**
| Class Name | Total Mutants | Killed Mutants | Surviving Mutants |
|---|---|---|---|
| Conversations | 90 | 0 | 90 |
| Quest | 16 | 0 | 16 |
| QuestLog | 33 | 1 | 32 |
| Shop | 42 | 0 | 42 |

**ui (excluding audio)**
| Class Name | Total Mutants | Killed Mutants | Surviving Mutants |
|---|---|---|---|
| Camera | 10 | 0 | 10 |
| GameView | 286 | 0 | 286 |
| InputMapper | 1 | 0 | 1 |
| SymbolLegend | 45 | 0 | 45 |
| TileRenderer | 1106 | 0 | 1106 |
| TitleScreen | 275 | 0 | 275 |

**ui.audio**
| Class Name | Total Mutants | Killed Mutants | Surviving Mutants |
|---|---|---|---|
| AudioPlayer | 45 | 0 | 45 |
| Sound | 7 | 0 | 7 |
| Synth | 64 | 0 | 64 |
| Tune | 45 | 0 | 45 |

**util**
| Class Name | Total Mutants | Killed Mutants | Surviving Mutants |
|---|---|---|---|
| Rng | 23 | 10 | 13 |
| SeedDeriver | 8 | 1 | 7 |
| SplitMixRng | 25 | 3 | 22 |
| WeightedTable | 24 | 10 | 14 |

**world**
| Class Name | Total Mutants | Killed Mutants | Surviving Mutants |
|---|---|---|---|
| Direction | 21 | 15 | 6 |
| FieldOfView | 57 | 31 | 26 |
| Floor | 108 | 31 | 77 |
| FloorParser | 19 | 13 | 6 |
| LineOfSight | 34 | 0 | 34 |
| Pathfinder | 38 | 19 | 19 |
| Position | 24 | 4 | 20 |
| Room | 113 | 28 | 85 |
| Terrain | 19 | 11 | 8 |
| Trap | 5 | 0 | 5 |
| Zone | 33 | 14 | 19 |