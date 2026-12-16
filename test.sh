#!/usr/bin/env bash
set -eu
cd "$(dirname "$0")"
mkdir -p build/tests
java -m jdk.compiler/com.sun.tools.javac.Main -d build/tests src/io/monazite/snakes/Game.java src/io/monazite/snakes/SisEffects.java src/io/monazite/snakes/OrdinaryCompletionSequence.java src/io/monazite/snakes/OriginalWhiteOccupancy.java src/io/monazite/snakes/OriginalPickupRetirement.java src/io/monazite/snakes/OriginalWordHud.java src/io/monazite/snakes/OriginalWhitePlatePose.java src/io/monazite/snakes/OriginalDeathFlow.java src/io/monazite/snakes/OriginalDeathLifeLayout.java src/io/monazite/snakes/OriginalDeathLifePixels.java src/io/monazite/snakes/OriginalRespawnTimeline.java src/io/monazite/snakes/OriginalHoleStep.java src/io/monazite/snakes/OriginalSignedEdgeStep.java src/io/monazite/snakes/OriginalWorldClock.java src/io/monazite/snakes/BoardGeometry.java src/io/monazite/snakes/TerrainChart.java src/io/monazite/snakes/OriginalFloorSurface.java src/io/monazite/snakes/PickupMesh.java src/io/monazite/snakes/PathLight.java src/io/monazite/snakes/VisualMotion.java src/io/monazite/snakes/SisPresentationMath.java src/io/monazite/snakes/OriginalIntro.java src/io/monazite/snakes/OriginalOpeningOverlay.java src/io/monazite/snakes/OriginalOpeningMaterial.java src/io/monazite/snakes/IntroTrigTable.java src/io/monazite/snakes/OriginalView.java src/io/monazite/snakes/OriginalFrameBuffer.java src/io/monazite/snakes/OriginalCamera.java src/io/monazite/snakes/OriginalCameraTarget.java src/io/monazite/snakes/OriginalCameraSpecial.java src/io/monazite/snakes/OriginalProjection.java src/io/monazite/snakes/OriginalIntroCamera.java src/io/monazite/snakes/OriginalTerrainMatrices.java src/io/monazite/snakes/RuntimeCamera.java src/io/monazite/snakes/OriginalSegmentPresentation.java src/io/monazite/snakes/GameViewport.java src/io/monazite/snakes/OpeningHudPlacement.java src/io/monazite/snakes/OriginalClockPlacement.java src/io/monazite/snakes/PlayScorePlacement.java src/io/monazite/snakes/StatusScrimCoverage.java src/io/monazite/snakes/MultiplierReadout.java src/io/monazite/snakes/OriginalHudVectorSource.java src/io/monazite/snakes/TouchControls.java src/io/monazite/snakes/OriginalSnakeHeadPose.java src/io/monazite/snakes/OriginalEnergyPose.java src/io/monazite/snakes/OriginalSpeedTile.java src/io/monazite/snakes/OriginalSnakeRingStations.java tests/*.java tests/sis-completion/*.java verification/white/*.java tests/sis-opening/PlayScorePlacementTest.java tests/sis-opening/StatusScrimCoverageTest.java tests/sis-opening/MultiplierReadoutTest.java tests/sis-opening/OriginalClockPlacementTest.java tests/sis-opening/OpeningClockRiseTest.java tests/sis-opening/OpeningClockDialSweepTest.java tests/sis-opening/OriginalHudVectorInkTest.java tests/sis-energy/OriginalEnergyPoseTest.java tests/sis-energy/OriginalSpeedTileTest.java tests/sis-energy/Bonus01WhiteRoutePartialTest.java tests/sis-energy/OriginalGreenPickupClockTest.java tests/sis-energy/SisGiantEnergyTest.java tests/sis-speed/SisLevel03MovementTest.java tests/sis-speed/SisTurnBudgetTest.java
java -cp build/tests io.monazite.snakes.SisPresentationMathTest
java -ea -cp build/tests io.monazite.snakes.TouchControlsTest
java -ea -cp build/tests io.monazite.snakes.SideTapPolicyTest
java -ea -cp build/tests io.monazite.snakes.FinishedTouchCancelTest
java -ea -cp build/tests io.monazite.snakes.RapidSecondTurnTest
java -ea -cp build/tests io.monazite.snakes.GameViewportTest
java -ea -cp build/tests io.monazite.snakes.OpeningHudPlacementTest
java -ea -cp build/tests io.monazite.snakes.PlayScorePlacementTest
java -ea -cp build/tests io.monazite.snakes.StatusScrimCoverageTest
java -ea -cp build/tests io.monazite.snakes.MultiplierReadoutTest
java -ea -cp build/tests io.monazite.snakes.OriginalClockPlacementTest
java -ea -cp build/tests io.monazite.snakes.OpeningClockRiseTest
java -Djava.awt.headless=true -ea -cp build/tests io.monazite.snakes.OpeningClockDialSweepTest
java -Djava.awt.headless=true -ea -cp build/tests io.monazite.snakes.OriginalHudVectorInkTest
java -ea -cp build/tests io.monazite.snakes.ScreenTurnTest
java -ea -cp build/tests io.monazite.snakes.OpeningStartTest
java -ea -cp build/tests io.monazite.snakes.OriginalOpeningOverlayTest
java -ea -cp build/tests io.monazite.snakes.OriginalOpeningMaterialTest
java -ea -cp build/tests io.monazite.snakes.OriginalSnakeRingStationsTest
java -ea -cp build/tests io.monazite.snakes.OriginalSnakeRingRealMapTest
java -ea -cp build/tests io.monazite.snakes.SisLevel03MovementTest
java -ea -cp build/tests io.monazite.snakes.SisTurnBudgetTest
java -ea -cp build/tests io.monazite.snakes.OriginalEnergyPoseTest
java -ea -cp build/tests io.monazite.snakes.OriginalSpeedTileTest
java -ea -cp build/tests io.monazite.snakes.Bonus01WhiteRoutePartialTest
java -ea -cp build/tests io.monazite.snakes.OriginalGreenPickupClockTest
java -ea -cp build/tests io.monazite.snakes.SisGiantEnergyTest
java -ea -cp build/tests io.monazite.snakes.OriginalTurnRouteTraceTest
java -ea -cp build/tests io.monazite.snakes.OriginalSnakeHeadPoseTest
java -ea -cp build/tests io.monazite.snakes.OriginalFlipProjectionTest
java -ea -cp build/tests io.monazite.snakes.OriginalDeathFlowTest
java -ea -cp build/tests io.monazite.snakes.DeathCameraCadenceTest
java -ea -cp build/tests io.monazite.snakes.OriginalRespawnTimelineTest
java -ea -cp build/tests io.monazite.snakes.OriginalDeathLifeLayoutTest
java -ea -cp build/tests io.monazite.snakes.OriginalDeathLifePixelsTest
java -ea -cp build/tests io.monazite.snakes.OriginalEdgePolicyTest
java -ea -cp build/tests io.monazite.snakes.CombinedRoundTripTest
java -ea -cp build/tests io.monazite.snakes.OriginalCompletionClockTest
java -ea -cp build/tests io.monazite.snakes.OrdinaryCompletionSceneTest
java -ea -cp build/tests io.monazite.snakes.SettlementConfirmTest
java -ea -cp build/tests io.monazite.snakes.OriginalWhiteActivationTest
java -ea -cp build/tests io.monazite.snakes.OriginalWhiteGeometryTest
java -ea -cp build/tests io.monazite.snakes.PreviewMapsTest
java -ea -cp build/tests io.monazite.snakes.TerrainChartTest
java -ea -cp build/tests io.monazite.snakes.OriginalSignedEdgeStepTest
java -ea -cp build/tests io.monazite.snakes.OriginalFloorSurfaceTest
java -ea -cp build/tests io.monazite.snakes.RuntimeCameraTest
java -ea -cp build/tests io.monazite.snakes.IntroTest
java -ea -cp build/tests io.monazite.snakes.ViewTest
java -ea -cp build/tests io.monazite.snakes.CameraTest
java -ea -cp build/tests io.monazite.snakes.CameraTargetTest
java -ea -cp build/tests io.monazite.snakes.TerrainMatrixTest
java -ea -cp build/tests io.monazite.snakes.CameraChainTest
java -ea -cp build/tests io.monazite.snakes.CameraSpecialTest
java -ea -cp build/tests io.monazite.snakes.ProjectionTest
java -ea -cp build/tests io.monazite.snakes.IntroCameraChainTest
java -ea -cp build/tests io.monazite.snakes.CameraLifecycleTest
java -ea -cp build/tests io.monazite.snakes.GeometryTest
java -ea -cp build/tests io.monazite.snakes.VisualTest
java -ea -cp build/tests io.monazite.snakes.PortTest
java -ea -cp build/tests io.monazite.snakes.WorldGameFixture
java -ea -cp build/tests io.monazite.snakes.Smoke
java -ea -cp build/tests io.monazite.snakes.Reach
java -Xmx${SNAKES_DRIVE_HEAP:-256m} -ea -cp build/tests io.monazite.snakes.DriveOrdinaryCompletion
