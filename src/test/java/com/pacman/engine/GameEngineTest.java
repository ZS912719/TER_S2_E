/*package com.pacman.engine;

import com.pacman.engine.ai.core.AiRegistry;
import com.pacman.engine.ai.core.GhostAI;
import com.pacman.engine.ai.ghost.AiRegistry;
import com.pacman.engine.ai.ghost.GhostAI;
import com.pacman.engine.entities.EntityState;
import com.pacman.engine.entities.Ghost;
import com.pacman.engine.entities.Pacman;
import com.pacman.engine.handlers.CollisionHandler;
import com.pacman.engine.handlers.PickupHandler;
import com.pacman.engine.model.Direction;
import com.pacman.engine.model.GhostConfig;
import com.pacman.engine.model.MazeMap;
import com.pacman.engine.replay.ReplayFrame;
import com.pacman.engine.replay.ReplayMetadata;
import com.pacman.engine.replay.ReplayRepository;
import com.pacman.engine.replay.ReplaySession;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.io.IOException;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GameEngineTest {

    private GameEngine gameEngine;
    private GameState mockGameState;
    private CollisionHandler mockCollisionHandler;
    private PickupHandler mockPickupHandler;
    private ReplayRepository mockReplayRepository;
    private WorldFactory mockWorldFactory;
    private AiRegistry mockAiRegistry;

    private Pacman mockPacman;
    private Ghost mockGhost;
    private GhostAI mockGhostAI;
    private MazeMap mockMazeMap;

    @BeforeEach
    void setUp() {
        mockGameState = mock(GameState.class);
        mockCollisionHandler = mock(CollisionHandler.class);
        mockPickupHandler = mock(PickupHandler.class);
        mockReplayRepository = mock(ReplayRepository.class);
        mockWorldFactory = mock(WorldFactory.class);
        mockAiRegistry = mock(AiRegistry.class);

        mockPacman = new Pacman(10, Direction.LEFT);
        mockGhostAI = mock(GhostAI.class);
        mockGhost = new Ghost("Blinky", 20, Direction.UP);
        mockGhost.setAI(mockGhostAI);

        mockMazeMap = mock(MazeMap.class);

        when(mockGameState.getPacman()).thenReturn(mockPacman);
        when(mockGameState.getGhosts()).thenReturn(Collections.singletonList(mockGhost));
        when(mockGameState.getMazeMap()).thenReturn(mockMazeMap);

        gameEngine = new GameEngine(
                mockGameState,
                mockCollisionHandler,
                mockPickupHandler,
                mockReplayRepository,
                mockWorldFactory,
                mockAiRegistry
        );
    }

    // 1. Initialization & Configuration Tests
    @Test
    void testConstructorInitialization() {
        assertNotNull(gameEngine.getState());
        assertFalse(gameEngine.isReplaying());
        assertFalse(gameEngine.isReplayPaused());
        assertFalse(gameEngine.isComparativeMode());
        assertEquals(0, gameEngine.getComparisonSteps());
        assertFalse(gameEngine.isComparisonGameOver());
    }

    @Test
    void testIntervalGettersAndSetters() {
        assertEquals(0.25f, gameEngine.getMoveInterval());
        assertEquals(0.25f, gameEngine.getPacmanMoveInterval());
        assertEquals(0.25f, gameEngine.getGhostMoveInterval());

        gameEngine.setMoveInterval(0.5f);
        assertEquals(0.5f, gameEngine.getMoveInterval());
        assertEquals(0.5f, gameEngine.getPacmanMoveInterval());
        assertEquals(0.5f, gameEngine.getGhostMoveInterval());
    }

    // 2. Normal Game Loop (`update` method) Tests
    @Test
    void testUpdate_NormalTick() {
        float delta = 0.1f;
        gameEngine.update(delta);

        verify(mockGameState).update(delta);
        verify(mockCollisionHandler).checkCollisions(mockGameState);
        assertEquals(0.35f - delta, gameEngine.getGhostMoveCooldown(), 0.001f);
    }

    // @Test
    // void testUpdate_GhostMovementTriggered() {
    //     float delta = 0.35f + 0.1f;
    //     when(mockGhostAI.getNextDirection(any(Ghost.class), any(GameState.class))).thenReturn(Direction.UP);
        
    //     gameEngine.update(delta);

    //     verify(mockGhostAI).getNextDirection(mockGhost, mockGameState);
    //     assertEquals(0.35f, gameEngine.getGhostMoveCooldown(), 0.001f);
    // }

    // 3. Entity Movement Logic Tests
    @Test
    void testMovePacman_ValidMove() {
        int currentNodeId = 10;
        int nextNodeId = 11;
        mockPacman.setNodeId(currentNodeId);

        when(mockMazeMap.getNeighborInDirection(currentNodeId, Direction.RIGHT)).thenReturn(nextNodeId);

        boolean moved = gameEngine.movePacman(Direction.RIGHT);

        assertTrue(moved);
        assertEquals(nextNodeId, mockPacman.getNodeId());
        assertEquals(currentNodeId, mockPacman.getPreviousNodeId());
        assertEquals(Direction.RIGHT, mockPacman.getDirection());
        verify(mockPickupHandler).handle(nextNodeId, mockGameState);
    }

    @Test
    void testMovePacman_InvalidMove() {
        int currentNodeId = 10;
        mockPacman.setNodeId(currentNodeId);
        mockPacman.setDirection(Direction.LEFT);

        when(mockMazeMap.getNeighborInDirection(currentNodeId, Direction.RIGHT)).thenReturn(null);

        boolean moved = gameEngine.movePacman(Direction.RIGHT);

        assertFalse(moved);
        assertEquals(currentNodeId, mockPacman.getNodeId());
        assertEquals(Direction.LEFT, mockPacman.getDirection()); // Unchanged
        verify(mockPickupHandler, never()).handle(anyInt(), any(GameState.class));
    }

    @Test
    void testMoveGhost_ValidMove() {
        int currentNodeId = 20;
        int nextNodeId = 21;
        mockGhost.setNodeId(currentNodeId);

        when(mockMazeMap.getNeighborInDirection(currentNodeId, Direction.DOWN)).thenReturn(nextNodeId);

        gameEngine.moveGhost(mockGhost, Direction.DOWN);

        assertEquals(nextNodeId, mockGhost.getNodeId());
        assertEquals(currentNodeId, mockGhost.getPreviousNodeId());
        assertEquals(Direction.DOWN, mockGhost.getDirection());
    }

    @Test
    void testMoveGhost_InvalidMove() {
        int currentNodeId = 20;
        mockGhost.setNodeId(currentNodeId);
        mockGhost.setDirection(Direction.UP);

        when(mockMazeMap.getNeighborInDirection(currentNodeId, Direction.DOWN)).thenReturn(null);

        gameEngine.moveGhost(mockGhost, Direction.DOWN);

        assertEquals(currentNodeId, mockGhost.getNodeId()); // Unchanged
        assertEquals(Direction.UP, mockGhost.getDirection()); // Unchanged
    }

    // 4. Ghost AI and Ghost House Tests (`updateGhosts`)
    @Test
    void testUpdateGhosts_NormalAI() {
        mockGhost.setInsideGhostHouse(false);
        when(mockGhostAI.getNextDirection(mockGhost, mockGameState)).thenReturn(Direction.LEFT);
        when(mockMazeMap.getNeighborInDirection(mockGhost.getNodeId(), Direction.LEFT)).thenReturn(25);

        // Advance cooldown to trigger updateGhosts
        gameEngine.update(0.35f);

        verify(mockGhostAI).getNextDirection(mockGhost, mockGameState);
        assertEquals(25, mockGhost.getNodeId());
        assertEquals(Direction.LEFT, mockGhost.getDirection());
    }

    @Test
    void testUpdateGhosts_GhostHouseExitSequence() {
        mockGhost.setInsideGhostHouse(true);
        mockGhost.setForcedExitPath(Arrays.asList(21, 22));

        when(mockGhostAI.getNextDirection(mockGhost, mockGameState)).thenReturn(Direction.UP);

        // First tick
        gameEngine.update(0.35f);
        assertEquals(21, mockGhost.getNodeId());
        assertTrue(mockGhost.isInsideGhostHouse());

        // Second tick
        gameEngine.update(0.35f);
        assertEquals(22, mockGhost.getNodeId());
        assertFalse(mockGhost.isInsideGhostHouse());
    }

    // 5. Replay Recording Tests
    @Test
    void testInitializeRecording() {
        gameEngine.initializeRecording("test_maze.json");

        assertEquals("test_maze.json", gameEngine.getCurrentMazeId());
        // Internal metadata verified through saveSession
    }

    @Test
    void testRecordFrame() throws IOException {
        gameEngine.initializeRecording("maze");
        mockPacman.setPowered(true);
        gameEngine.update(0.1f);

        ArgumentCaptor<ReplaySession> sessionCaptor = ArgumentCaptor.forClass(ReplaySession.class);
        gameEngine.saveSession("test_save");

        verify(mockReplayRepository).save(eq("test_save"), sessionCaptor.capture());
        ReplaySession session = sessionCaptor.getValue();
        assertFalse(session.getFrames().isEmpty());
        
        ReplayFrame firstFrame = session.getFrames().get(0);
        assertTrue(firstFrame.isPacmanPowered());
        assertEquals(mockPacman.getNodeId(), firstFrame.getPacman().getNodeId());
        assertEquals(mockGhost.getNodeId(), firstFrame.getGhosts().get(mockGhost.getName()).getNodeId());
    }

    // 6. Replay Playback Tests
    // @Test
    // void testStartReplay_StatePreparation() throws IOException {
    //     ReplayMetadata metadata = new ReplayMetadata("maze1", 1, Collections.singletonMap("Blinky", "Random"));
    //     ReplayFrame frame = new ReplayFrame(
    //             new EntityState(15, Direction.UP),
    //             Collections.singletonMap("Blinky", new EntityState(30, Direction.DOWN)),
    //             false
    //     );
    //     ReplaySession session = new ReplaySession(metadata, Collections.singletonList(frame));

    //     when(mockReplayRepository.load("replay1")).thenReturn(session);
    //     when(mockReplayRepository.loadMaze("maze1")).thenReturn(mockMazeMap);
    //     when(mockWorldFactory.createCustomGhosts(anyList())).thenReturn(Collections.singletonList(mockGhost));

    //     gameEngine.startReplay("replay1");

    //     assertTrue(gameEngine.isReplaying());
    //     verify(mockGameState).setMazeMap(mockMazeMap);
    //     verify(mockGameState).replaceItems(anySet(), anySet());
    // }

    // @Test
    // void testUpdate_ReplayTick() throws IOException {
    //     ReplayMetadata metadata = new ReplayMetadata("maze1", 1, Collections.singletonMap("Blinky", "Random"));
    //     ReplayFrame frame = new ReplayFrame(
    //             new EntityState(15, Direction.UP),
    //             Collections.singletonMap("Blinky", new EntityState(30, Direction.DOWN)),
    //             true
    //     );
    //     ReplaySession session = new ReplaySession(metadata, Collections.singletonList(frame));

    //     when(mockReplayRepository.load("replay1")).thenReturn(session);
    //     when(mockReplayRepository.loadMaze("maze1")).thenReturn(mockMazeMap);
    //     when(mockWorldFactory.createCustomGhosts(anyList())).thenReturn(Collections.singletonList(mockGhost));
        
    //     gameEngine.startReplay("replay1");
        
    //     // Advance frame time
    //     gameEngine.update(1.0f); // with replaySpeed=1.0, this triggers 1 frame

    //     assertEquals(15, mockPacman.getNodeId());
    //     assertEquals(Direction.UP, mockPacman.getDirection());
    //     assertTrue(mockPacman.isPowered());

    //     assertEquals(30, mockGhost.getNodeId());
    //     assertEquals(Direction.DOWN, mockGhost.getDirection());
    // }

    // @Test
    // void testStopReplayAndRestore() throws IOException {
    //     ReplayMetadata metadata = new ReplayMetadata("maze1", 1, Collections.singletonMap("Blinky", "Random"));
    //     ReplayFrame frame = new ReplayFrame(
    //             new EntityState(15, Direction.UP),
    //             Collections.singletonMap("Blinky", new EntityState(30, Direction.DOWN)),
    //             false
    //     );
    //     ReplaySession session = new ReplaySession(metadata, Collections.singletonList(frame));

    //     when(mockReplayRepository.load("replay1")).thenReturn(session);
    //     when(mockReplayRepository.loadMaze("maze1")).thenReturn(mockMazeMap);
    //     when(mockWorldFactory.createCustomGhosts(anyList())).thenReturn(Collections.singletonList(mockGhost));

    //     int originalPacmanNode = mockPacman.getNodeId();
    //     Direction originalPacmanDir = mockPacman.getDirection();

    //     gameEngine.startReplay("replay1");
    //     gameEngine.update(1.0f); // Process the only frame
    //     gameEngine.update(1.0f); // Process beyond frames to trigger stop

    //     assertFalse(gameEngine.isReplaying());
    //     assertEquals(originalPacmanNode, mockPacman.getNodeId());
    //     assertEquals(originalPacmanDir, mockPacman.getDirection());
    // }

    // 7. Comparative Mode Tests
    // @Test
    // void testStartComparison() throws IOException {
    //     ReplayMetadata metadata = new ReplayMetadata("maze1", 1, Collections.singletonMap("Blinky", "Random"));
    //     ReplaySession session = new ReplaySession(metadata, Collections.emptyList());
    //     when(mockReplayRepository.load("replay1")).thenReturn(session);
    //     when(mockReplayRepository.loadMaze("maze1")).thenReturn(mockMazeMap);
    //     when(mockWorldFactory.createCustomGhosts(anyList())).thenReturn(Collections.singletonList(mockGhost));

    //     List<GhostConfig> newConfigs = Collections.singletonList(new GhostConfig("Blue", "Smart"));
        
    //     gameEngine.startComparison("replay1", newConfigs);

    //     assertTrue(gameEngine.isComparativeMode());
    //     assertTrue(gameEngine.isReplaying());
    //     assertEquals(0, gameEngine.getComparisonSteps());
    //     assertFalse(gameEngine.isComparisonGameOver());
    // }

    // @Test
    // void testUpdate_ComparativeReplay() throws IOException {
    //     ReplayMetadata metadata = new ReplayMetadata("maze1", 1, Collections.singletonMap("Blinky", "Random"));
    //     ReplayFrame frame = new ReplayFrame(
    //             new EntityState(15, Direction.UP),
    //             Collections.singletonMap("Blinky", new EntityState(30, Direction.DOWN)), // Recorded ghost state
    //             false
    //     );
    //     ReplaySession session = new ReplaySession(metadata, Collections.singletonList(frame));

    //     when(mockReplayRepository.load("replay1")).thenReturn(session);
    //     when(mockReplayRepository.loadMaze("maze1")).thenReturn(mockMazeMap);
    //     when(mockWorldFactory.createCustomGhosts(anyList())).thenReturn(Collections.singletonList(mockGhost));

    //     gameEngine.startComparison("replay1", Collections.emptyList());
        
    //     // Mock AI for comparative ghost move
    //     when(mockGhostAI.getNextDirection(any(), any())).thenReturn(Direction.LEFT);
    //     when(mockMazeMap.getNeighborInDirection(mockGhost.getNodeId(), Direction.LEFT)).thenReturn(40);
        
    //     // Advance frame time, needs enough to trigger ghost movement in comparative mode
    //     for (int i = 0; i < 30; i++) {
    //          gameEngine.update(1.0f);
    //          if (gameEngine.isComparisonGameOver()) break;
    //     }

    //     // Pacman should follow replay
    //     assertEquals(15, mockPacman.getNodeId());
    //     assertEquals(Direction.UP, mockPacman.getDirection());

    //     // In comparative mode, ghost should follow its own AI, not the replay frame
    //     verify(mockGhostAI, atLeastOnce()).getNextDirection(mockGhost, mockGameState);
    //     verify(mockCollisionHandler, atLeastOnce()).checkCollisionsComp(mockGameState);
    // }

    // @Test
    // void testCheckComparisonCollision_GameOver() throws IOException {
    //     ReplayMetadata metadata = new ReplayMetadata("maze1", 1, Collections.singletonMap("Blinky", "Random"));
    //     ReplayFrame frame = new ReplayFrame(
    //             new EntityState(15, Direction.UP),
    //             Collections.singletonMap("Blinky", new EntityState(30, Direction.DOWN)),
    //             false
    //     );
    //     ReplaySession session = new ReplaySession(metadata, Arrays.asList(frame, frame)); // Give enough frames

    //     when(mockReplayRepository.load("replay1")).thenReturn(session);
    //     when(mockReplayRepository.loadMaze("maze1")).thenReturn(mockMazeMap);
    //     when(mockWorldFactory.createCustomGhosts(anyList())).thenReturn(Collections.singletonList(mockGhost));

    //     when(mockCollisionHandler.checkCollisionsComp(mockGameState)).thenReturn(true);

    //     gameEngine.startComparison("replay1", Collections.emptyList());
    //     gameEngine.update(1.0f);

    //     assertTrue(gameEngine.isComparisonGameOver());
    // }

    // 8. Custom Game Tests
    @Test
    void testStartNewCustomGame() {
        List<GhostConfig> configs = Arrays.asList(new GhostConfig("Pink", "Random"));
        Ghost customGhost = new Ghost("Pinky", 50, Direction.DOWN);
        customGhost.setAI(mockGhostAI);
        
        when(mockWorldFactory.createCustomGhosts(configs)).thenReturn(Collections.singletonList(customGhost));
        
        // Ensure mutable ghost list in GameState mock
        List<Ghost> ghostList = new ArrayList<>(Collections.singletonList(mockGhost));
        when(mockGameState.getGhosts()).thenReturn(ghostList);

        gameEngine.startNewCustomGame(configs, "custom_maze");

        assertFalse(gameEngine.isReplaying());
        verify(mockGameState).respawnPacman();
        assertEquals(1, ghostList.size());
        assertEquals("Pinky", ghostList.get(0).getName());
        assertEquals("custom_maze", gameEngine.getCurrentMazeId());
    }
}
*/