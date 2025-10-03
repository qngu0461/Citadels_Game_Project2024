package citadels.model;

import citadels.commands.CommandHandler;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.Scanner;
import java.util.stream.Collectors;

import citadels.abilities.DistrictAbilityFactory;
import citadels.abilities.DistrictAbilityFactory.BellTowerAbility;
import citadels.abilities.DistrictAbilityFactory.HauntedCityAbility;

/**
 * Manages the overall state and flow of the Citadels game.
 */
public class Game {
    private final List<Player> players;
    private final Deck<DistrictCard> districtDeck;
    private final Deck<CharacterCard> characterDeck;
    @JsonIgnore
    private final Random random;
    private final long randomSeed;
    private Player crownedPlayer;
    private boolean debugMode;
    private final GameState gameState;
    private boolean lastRound;
    private List<DistrictCard> districtsBuiltLastRound;
    public static enum GamePhase { SELECTION, TURN, GAME_OVER }
    private GamePhase currentPhase = GamePhase.SELECTION;
    private int currentTurnRank = 1;
    private CharacterCard faceDownDiscard;

    /**
     * Constructs a new game instance.
     *
     * @param districtDeck the district card deck
     * @param characterDeck the character card deck
     * @param seed the seed for deterministic randomness
     */
    public Game(Deck<DistrictCard> districtDeck, Deck<CharacterCard> characterDeck, long seed) {
        this.districtDeck = districtDeck;
        this.characterDeck = characterDeck;
        this.randomSeed = seed;
        this.random = new Random(seed);
        this.players = new ArrayList<>();
        this.debugMode = false;
        this.gameState = new GameState(this);
        this.lastRound = false;
        this.districtsBuiltLastRound = new ArrayList<>();
        this.faceDownDiscard = null;
    }

    /**
     * Runs the main game loop, initializing or resuming based on the isLoaded flag.
     *
     * @param isLoaded true if loading from a saved game; false to start a new game
     */
    public void run(boolean isLoaded) {
        if (!isLoaded) {
            initialize();
        } else {
            // Validate loaded game state
            if (players.isEmpty()) {
                System.out.println("Loaded game state is invalid: No players found. Starting a new game.");
                initialize();
            } else if (crownedPlayer == null) {
                System.out.println("Loaded game state is invalid: No crowned player assigned. Starting a new game.");
                initialize();
            } else if (currentPhase == GamePhase.GAME_OVER) {
                calculateScores();
                return;
            }
        }

        while (!isGameOver()) {
            districtsBuiltLastRound.clear();
            if (currentPhase == GamePhase.SELECTION) {
                selectionPhase();
                currentPhase = GamePhase.TURN;
                currentTurnRank = 1;
            } else if (currentPhase == GamePhase.TURN) {
                turnPhase();
                currentPhase = GamePhase.SELECTION;
            }
        }

        currentPhase = GamePhase.GAME_OVER;
        calculateScores();
    }

    /**
     * Sets up a new game by asking for player count, creating players,
     * shuffling the deck, dealing cards and gold, and assigning the crown.
     */
    public void initialize() {
        System.out.println("Enter how many players [4-7]:");
        int numPlayers;
        while (true) {
            try {
                System.out.print("> ");
                numPlayers = Integer.parseInt(new Scanner(System.in).nextLine());
                if (numPlayers >= 4 && numPlayers <= 7) {
                    break;
                }
                System.out.println("Number of players must be between 4 and 7.");
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number between 4 and 7.");
            }
        }

        players.add(new HumanPlayer(1, this));
        for (int i = 2; i <= numPlayers; i++) {
            players.add(new AIPlayer(i, this, random));
        }

        System.out.println("Shuffling deck...");
        districtDeck.shuffle();
        System.out.println("Adding characters...");
        System.out.println("Dealing cards...");
        for (Player player : players) {
            player.addGold(2);
            for (int i = 0; i < 4; i++) {
                DistrictCard card = districtDeck.draw();
                if (card != null) {
                    player.addCardToHand(card);
                }
            }
        }

        crownedPlayer = players.get(random.nextInt(players.size()));
        System.out.println("Starting Citadels with " + numPlayers + " players...");
        System.out.println("You are player 1");
    }

    /**
     * Handles the character selection phase of the game.
     * If loading from a saved game, restores the selection state;
     * otherwise, initializes a new selection process.
     */
    private void selectionPhase() {
        List<CharacterCard> available;
        List<Integer> selectedPlayers;

        // Check if continuing from saved game state
        if (gameState.getAvailableCharacters() != null && !gameState.getAvailableCharacters().isEmpty()) {
            // Restore previous selection state
            available = new ArrayList<>(gameState.getAvailableCharacters());
            selectedPlayers = new ArrayList<>(gameState.getSelectedPlayers());
        } else {
            // Start new selection phase
            characterDeck.shuffle();
            available = new ArrayList<>(characterDeck.getCards());
            discardCards(available);
            waitForT();
            selectedPlayers = new ArrayList<>();
        }

        // Save current state for possible resume
        gameState.setAvailableCharacters(available);
        gameState.setSelectedPlayers(selectedPlayers);

        selectCharacters(available);
        System.out.println("\nCharacter choosing is over, action round will now begin.");

        // Clear saved state after SELECTION phase ends
        gameState.setAvailableCharacters(new ArrayList<>());
        gameState.setSelectedPlayers(new ArrayList<>());
    }

    /**
     * Discards character cards at the start of the selection phase.
     *
     * @param available the list of available character cards
     */
    private void discardCards(List<CharacterCard> available) {
        int numPlayers = players.size();
        int faceUpDiscards = numPlayers == 4 ? 2 : (numPlayers == 5 ? 1 : 0);
        int faceDownDiscards = 1;
        List<CharacterCard> faceUp = new ArrayList<>();
        List<CharacterCard> faceDown = new ArrayList<>();

        // Display information
        if (crownedPlayer != null) {
            System.out.println("Player " + crownedPlayer.getId() + " is the crowned player and goes first.");
        } else {
            System.out.println("No crowned player assigned yet.");
        }
        System.out.println("Press t to process turns");
        System.out.println("==================");
        System.out.println("SELECTION PHASE");
        System.out.println("==================");

        // Discard cards face-down
        for (int i = 0; i < faceDownDiscards; i++) {
            if (available.isEmpty()) {
                System.out.println("No characters available to discard face-down.");
                break;
            }
            CharacterCard discarded = available.remove(random.nextInt(available.size()));
            faceDown.add(discarded);
            faceDownDiscard = discarded;
        }
        System.out.println("A mystery character was removed.");

        // Discard cards face-up
        for (int i = 0; i < faceUpDiscards; i++) {
            if (available.isEmpty()) {
                System.out.println("No characters available to discard face-up.");
                break;
            }
            CharacterCard discarded = available.remove(random.nextInt(available.size()));
            while (discarded.getType() == CharacterType.KING) {
                System.out.println("The King cannot be visibly removed, trying again..");
                available.add(discarded);
                Collections.shuffle(available);
                if (available.isEmpty()) {
                    System.out.println("No characters available to discard after retry.");
                    break;
                }
                discarded = available.remove(random.nextInt(available.size()));
            }
            faceUp.add(discarded);
        }
        for (CharacterCard card : faceUp) {
            System.out.println(card.getName() + " was removed.");
        }
    }

    /**
     * Allows each player to choose a character from the available pool.
     * Handles standard and 7-player game logic, including the 7th player's extra choice.
     *
     * @param available the list of available character cards
     */
    private void selectCharacters(List<CharacterCard> available) {
        int numPlayers = players.size();
        int currentPlayerIndex = players.indexOf(crownedPlayer);

        int playersToSelect = Math.min(numPlayers, numPlayers == 7 ? 6 : numPlayers);
        for (int i = 0; i < playersToSelect; i++) {
            Player player = players.get((currentPlayerIndex + i) % numPlayers);
            // Let the player choose if they haven't already
            if (!gameState.getSelectedPlayers().contains(player.getId())) {
                CharacterCard chosen = player.chooseCharacter(available);
                if (chosen != null) {
                    System.out.println("Player " + player.getId() + " chose a character.");
                    gameState.getSelectedPlayers().add(player.getId());
                    waitForT();
                }
            }
        }

        // Special rule for 7-player games: last player chooses from one extra hidden card
        if (numPlayers == 7) {
            Player seventhPlayer = players.get((currentPlayerIndex + 6) % numPlayers);
            if (!gameState.getSelectedPlayers().contains(seventhPlayer.getId())) {
                available.add(faceDownDiscard);
                System.out.println("Player " + seventhPlayer.getId() + " chooses from the remaining card and the face-down card.");
                if (debugMode) {
                    System.out.println("DEBUG: Available cards for Player " + seventhPlayer.getId() + ": " + available.stream()
                            .map(CharacterCard::getName)
                            .collect(Collectors.joining(", ")));
                }
                CharacterCard chosen = seventhPlayer.chooseCharacter(available);
                if (chosen != null) {
                    faceDownDiscard = available.isEmpty() ? null : available.get(0);
                    System.out.println("Player " + seventhPlayer.getId() + " chose a character.");
                    if (debugMode) {
                        System.out.println("DEBUG: Player " + seventhPlayer.getId() + " chose " + chosen.getName() + ", remaining card: " + (faceDownDiscard != null ? faceDownDiscard.getName() : "none"));
                    }
                    gameState.getSelectedPlayers().add(seventhPlayer.getId());
                    waitForT();
                }
            }
        }
    }

    /**
     * Executes the turn phase where players act in character rank order.
     * Resets turn-related statuses after all characters have acted.
     */
    private void turnPhase() {
        System.out.println("");
        System.out.println("==================");
        System.out.println("TURN PHASE");
        System.out.println("==================");
        for (int rank = currentTurnRank; rank <= 8; rank++) {
            processCharacterTurn(rank);
            currentTurnRank = rank + 1;
        }

        // Reset all players' statuses at the end of the turn phase
        for (Player player : players) {
            player.setAssassinated(false);
            player.resetTurnState();
        }

        ((CharacterDeck) characterDeck).resetStolen();

        System.out.println("Everyone is done, new round!");
        currentTurnRank = 1;
    }

    /**
     * Processes the actions for a character based on their rank in the current round.
     *
     * @param rank the rank of the character whose turn is being processed
     */
    private void processCharacterTurn(int rank) {
        CharacterCard character = ((CharacterDeck) characterDeck).getCardByRank(rank);
        Player player = null;
        for (Player p : players) {
            if (p.getCharacter() != null && p.getCharacter().getRank() == rank) {
                player = p;
                break;
            }
        }
        System.out.println(rank + ": " + character.getName());
        if (player == null) {
            System.out.println("No one is the " + character.getName());
            waitForT();
            return;
        }

        System.out.println("Player " + player.getId() + " is the " + character.getName());

        handleThiefAction(rank, player, character);

        boolean hasHospital = player.getCity().stream().anyMatch(d -> d.getName().equals("Hospital"));

        // Handle assassinated player with no Hospital
        if (player.isAssassinated() && !hasHospital) {
            System.out.println("Player " + player.getId() + " loses their turn because they were assassinated.");
            if (character.getName().equals("King")) {
                setCrownedPlayer(player);
            }
            player.setTakenTurn(true);
            waitForT();
            return;
        }

        // Handle assassinated player with Hospital
        if (player.isAssassinated() && hasHospital) {
            handleHospitalTurn(player);
            player.setTakenTurn(true);
            waitForT();
        }
        else if (!player.hasTakenTurn()) {
            // execute this player ability
            player.takeTurn(); // Handle all AI and Player' character ability
            if (!(player instanceof HumanPlayer) || ((HumanPlayer) player).isTurnEnded()) {
                waitForT();
            }
        }
        else {
            waitForT();
        }
        if (player instanceof AIPlayer && debugMode) {
            System.out.println("Debug: " + player.getHand().stream()
                    .map(DistrictCard::toString)
                    .collect(Collectors.joining(", ")));
        }
    }

    /**
     * Handles the Thief's action during a character's turn.
     * If the character being processed is the one targeted by the Thief,
     * and they are not assassinated, their gold is stolen and given to the Thief.
     *
     * @param rank      the rank of the current character being processed
     * @param player    the player who owns the character of this rank
     * @param character the character card associated with the rank
     */
    private void handleThiefAction(int rank, Player player, CharacterCard character) {
        CharacterCard stolenCharacter = ((CharacterDeck) characterDeck).getStolenCharacter();
        Player thiefPlayer = null;
        // Get player who is a thief
        for (Player p : players) {
            if (p.getCharacter() != null && p.getCharacter().getRank() == 2) {
                thiefPlayer = p;
                break;
            }
        }
        // Check the current character is being stolen by thief or not
        if (stolenCharacter != null && stolenCharacter.getRank() == rank && thiefPlayer != null && !player.isAssassinated()) {
            int stolenGold = player.getGold();
            player.addGold(-stolenGold);
            thiefPlayer.addGold(stolenGold);
            System.out.println("The Thief steals " + stolenGold + " gold from the " + character.getName() + " (Player " + player.getId() + ")");
            ((CharacterDeck) characterDeck).resetStolen();
        } else if (stolenCharacter != null && stolenCharacter.getRank() == rank && thiefPlayer != null) {
            System.out.println("Cannot steal from Player " + player.getId() + " (" + character.getName() + ") because they were assassinated.");
        }
    }

    /**
     * Handles the turn of an assassinated player if they own the "Hospital" district.
     *
     * @param player the player who is assassinated but owns a Hospital
     */
    private void handleHospitalTurn(Player player) {
        System.out.println("Player " + player.getId()
                + " is assassinated but can take an action due to Hospital (no building or character powers).");
        if (player instanceof HumanPlayer) {
            processHospitalCommands((HumanPlayer) player);
        } else {
            executeAIHospitalActions(player);
        }
    }

    /**
     * Processes limited commands for a human player who is assassinated but owns a Hospital.
     * The player may use district abilities, but cannot build or use character powers.
     *
     * @param player the human player taking their restricted turn
     */
    private void processHospitalCommands(HumanPlayer player) {
        while (true) {
            System.out.print("> ");
            String input = new Scanner(System.in).nextLine().toLowerCase();
            String[] parts = input.split("\\s+");
            if (parts.length > 0 && parts[0].equals("end")) {
                System.out.println("You ended your turn.");
                break;
            }
            if (parts.length > 0 && (parts[0].equals("build") ||
                    (parts[0].equals("action") && parts.length > 1 && parts[1].matches("swap|redraw|destroy")))) {
                System.out.println("Cannot build or use character powers while assassinated with Hospital.");
                continue;
            }
            if (!player.getCommandHandler().handleCommand(input)) {
                break;
            }
        }
    }

    /**
     * Executes district abilities for an assassinated AI player who owns a Hospital.
     * Character abilities and Armory are skipped.
     *
     * @param player the AI player taking a restricted turn
     */
    private void executeAIHospitalActions(Player player) {
        for (DistrictCard district : player.getCity()) {
            if (district.getAbility() != null && !district.getName().equals("Armory")) {
                district.getAbility().execute(player, this, district);
            }
        }
    }

    /**
     * Waits for the player to enter the 't' command to continue.
     * Allows optional commands like 'save', 'help', and 'debug' during the wait.
     */
    private void waitForT() {
        HumanPlayer humanPlayer = getHumanPlayer();
        CommandHandler commandHandler = humanPlayer != null ? humanPlayer.getCommandHandler() : null;
        while (true) {
            System.out.print("> ");
            String input = new Scanner(System.in).nextLine().toLowerCase();
            if (commandHandler != null && (input.startsWith("save ") || input.equals("save"))) {
                commandHandler.handleCommand(input); // process command for human player's turn phase
                continue;
            } else if (input.equals("t")) {
                break;
            } else if (input.equals("help")) {
                CommandHandler.displayHelp();
            } else if (input.equals("debug")) {
                toggleDebugMode();
            } else {
                System.out.println("Invalid command. Press 't' to continue, or use 'save', 'help', or 'debug'.");
            }
        }
    }

    /**
     * Returns the human player in the game.
     *
     * @return the HumanPlayer instance, or null if none found
     */
    public HumanPlayer getHumanPlayer() {
        for (Player player : players) {
            if (player instanceof HumanPlayer) {
                return (HumanPlayer) player;
            }
        }
        return null;
    }

    /**
     * Determines whether the game has reached its end condition.
     *
     * @return true if the game is over; false otherwise
     */
    public boolean isGameOver() {
        boolean bellTowerActive = players.stream()
                .flatMap(p -> p.getCity().stream())
                .anyMatch(d -> d.getName().equals("Bell Tower") &&
                        ((BellTowerAbility) d.getAbility()).isEndAtSeven());
        if (bellTowerActive) {
            return players.stream().anyMatch(player -> player.getCity().size() >= 7);
        }
        boolean anyEight = players.stream().anyMatch(player -> player.getCity().size() >= 8);
        if (anyEight) {
            lastRound = true;
        }
        return anyEight;
    }

    /** Calculates the final scores of all players and determines the winner.*/
    private void calculateScores() {
        Player winner = null;
        int maxScore = -1;
        int highestRank = -1;
        Player firstToComplete = null;
        for (Player player : players) {
            if (player.getCity().size() >= 8) {
                firstToComplete = player;
                break;
            }
        }

        for (Player player : players) {
            int score = calculatePlayerScore(player, firstToComplete);
            if (score > maxScore) {
                maxScore = score;
                winner = player;
                highestRank = player.getCharacter() != null ? player.getCharacter().getRank() : -1;
            } else if (score == maxScore && player.getCharacter() != null) {
                int rank = player.getCharacter().getRank();
                if (rank > highestRank) {
                    winner = player;
                    highestRank = rank;
                }
            }
        }

        if (winner == null) {
            System.out.println("\nNo winner could be determined. All players have a score of 0 or no players exist.");
            return;
        }

        System.out.println("\nWinner: Player " + winner.getId() + " with score " + maxScore);
    }

    /**
     * Calculates the total score for a player based on their city.
     *
     * @param player the player whose score is being calculated
     * @param firstToComplete the first player to complete their city (8 districts)
     * @return the final score for the player
     */
    private int calculatePlayerScore(Player player, Player firstToComplete) {
        int score = 0;
        boolean[] types = new boolean[5];
        System.out.println("\nScore breakdown for Player " + player.getId() + ":");
        System.out.println("Districts: " + (player.getCity().isEmpty() ? "-" : player.getCity().stream()
                .map(d -> d.getName() + " [" + d.getColor() + d.getCost() + "]")
                .collect(Collectors.joining(", "))));

        for (DistrictCard district : player.getCity()) {
            score += district.getPoints();
            // If Haunted City was used, account for its chosen color instead of its printed color
            if (district.getName().equals("Haunted City") && !districtsBuiltLastRound.contains(district)) {
                HauntedCityAbility ability = (HauntedCityAbility) district.getAbility();
                Color chosenColor = ability.getChosenColor();
                if (chosenColor != null) {
                    if (chosenColor == Color.RED) types[0] = true;
                    else if (chosenColor == Color.YELLOW) types[1] = true;
                    else if (chosenColor == Color.GREEN) types[2] = true;
                    else if (chosenColor == Color.BLUE) types[3] = true;
                    else if (chosenColor == Color.PURPLE) types[4] = true;
                }
            } else {
                if (district.getColor() == Color.RED) types[0] = true;
                else if (district.getColor() == Color.YELLOW) types[1] = true;
                else if (district.getColor() == Color.GREEN) types[2] = true;
                else if (district.getColor() == Color.BLUE) types[3] = true;
                else if (district.getColor() == Color.PURPLE) types[4] = true;
            }
        }
        System.out.println("Base score: " + score);

        boolean hasAllTypes = true;
        for (boolean type : types) {
            if (!type) {
                hasAllTypes = false;
                break;
            }
        }

        // Bonus: all 5 colors represented at least once
        if (hasAllTypes) {
            System.out.println("All district types: +3");
            score += 3;
        }

        // Bonus: completed city
        if (player.getCity().size() >= 8) {
            if (player == firstToComplete) {
                System.out.println("First to complete city: +4");
                score += 4;
            } else {
                System.out.println("Completed city: +2");
                score += 2;
            }
        }

        // Bonus: purple districts with special effects
        score += calculatePurpleDistrictBonuses(player);
        System.out.println("Total score: " + score);
        return score;
    }

    /**
     * Calculates bonus points from special purple districts that have scoring abilities.
     *
     * @param player the player whose purple district bonuses are being calculated
     * @return the total bonus score from applicable purple districts
     */
    private int calculatePurpleDistrictBonuses(Player player) {
        int score = 0;
        for (DistrictCard district : player.getCity()) {
            if (district.getAbility() != null) {
                int bonus = district.getAbility().calculateBonus(player, this, district);

                // Add the bonus if it contributes positively
                if (bonus > 0) {
                    System.out.println(district.getName() + " bonus: +" + bonus);
                    score += bonus;
                }
            }
        }
        return score;
    }

    /** Toggles debug mode and prints the current state. */
    public void toggleDebugMode() {
        debugMode = !debugMode;
        System.out.println(debugMode ? "Enabled debug mode. You can now see all player's hands."
                : "Disabled debug mode. You will no longer see all player's hands.");
    }

    /** Returns whether debug mode is enabled. */
    public boolean isDebugMode() {
        return debugMode;
    }

    /** Sets the debug mode state. */
    public void setDebugMode(boolean debugMode) {
        this.debugMode = debugMode;
    }

    /** Returns the list of players. */
    public List<Player> getPlayers() {
        return players;
    }

    /** Returns the district deck. */
    public Deck<DistrictCard> getDistrictDeck() {
        return districtDeck;
    }

    /** Returns the character deck. */
    public Deck<CharacterCard> getCharacterDeck() {
        return characterDeck;
    }

    /** Returns the current crowned player. */
    public Player getCrownedPlayer() {
        return crownedPlayer;
    }

    /**
     * Sets the crowned player and triggers Throne Room bonus if applicable.
     *
     * @param player the new crowned player
     */
    public void setCrownedPlayer(Player player) {
        if (this.crownedPlayer != player) {
            this.crownedPlayer = player;
            for (Player p : players) {
                if (p.getCity().stream().anyMatch(d -> d.getName().equals("Throne Room"))) {
                    p.addGold(1);
                    System.out.println("Player " + p.getId() + " received 1 gold from Throne Room due to crown change.");
                }
            }
        }
    }

    /** Returns the current game state. */
    public GameState getGameState() {
        return gameState;
    }

    /** Returns the random seed used by the game. */
    public long getRandomSeed() {
        return randomSeed;
    }

    /**
     * Adds a district built in the last round.
     *
     * @param district the district card built
     */
    public void addDistrictBuiltLastRound(DistrictCard district) {
        districtsBuiltLastRound.add(district);
    }

    /** Returns whether the game is in its last round. */
    public boolean isLastRound() {
        return lastRound;
    }

    /** Sets whether the current round is the last round. */
    public void setLastRound(boolean lastRound) {
        this.lastRound = lastRound;
    }

    /** Returns a copy of districts built in the last round. */
    public List<DistrictCard> getDistrictsBuiltLastRound() {
        return new ArrayList<>(districtsBuiltLastRound);
    }

    /** Returns the current game phase. */
    public GamePhase getCurrentPhase() {
        return currentPhase;
    }

    /**
     * Sets the current game phase.
     *
     * @param phase the new game phase
     */
    public void setCurrentPhase(GamePhase phase) {
        this.currentPhase = phase;
    }

    /** Returns the current character turn rank. */
    public int getCurrentTurnRank() {
        return currentTurnRank;
    }

    /**
     * Sets the current character turn rank.
     *
     * @param rank the new turn rank
     */
    public void setCurrentTurnRank(int rank) {
        this.currentTurnRank = rank;
    }
}