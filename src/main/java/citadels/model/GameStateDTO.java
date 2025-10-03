package citadels.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

/**
 * Data Transfer Object for saving and loading the game state.
 */
@JsonIgnoreProperties(ignoreUnknown = true) // Ignores unknown fields when deserializing
public class GameStateDTO {
    private final long randomSeed;
    private final List<PlayerDTO> players;
    private final DeckDTO districtDeck;
    private final CharacterDeckDTO characterDeck;
    private final int crownedPlayerId;
    private final boolean debugMode;
    private final boolean lastRound;
    private final List<DistrictCardDTO> districtsBuiltLastRound;
    private final Game.GamePhase currentPhase;
    private final int currentTurnRank;
    private final List<CharacterCardDTO> availableCharacters;
    private final List<Integer> selectedPlayers;
    private final boolean isChoosingCharacter;

    /**
     * Constructs a new GameStateDTO instance.
     *
     * @param randomSeed the random seed used in the game
     * @param players the list of saved players
     * @param districtDeck the saved district deck
     * @param characterDeck the saved character deck
     * @param crownedPlayerId the ID of the crowned player
     * @param debugMode whether debug mode was enabled
     * @param lastRound whether it was the last round
     * @param districtsBuiltLastRound list of districts built last round
     * @param currentPhase the current game phase
     * @param currentTurnRank the current character rank being processed
     * @param availableCharacters characters available for selection
     * @param selectedPlayers list of player IDs who have chosen characters
     * @param isChoosingCharacter whether character selection is in progress
     */
    @JsonCreator
    public GameStateDTO(
            @JsonProperty("randomSeed") long randomSeed,
            @JsonProperty("players") List<PlayerDTO> players,
            @JsonProperty("districtDeck") DeckDTO districtDeck,
            @JsonProperty("characterDeck") CharacterDeckDTO characterDeck,
            @JsonProperty("crownedPlayerId") int crownedPlayerId,
            @JsonProperty("debugMode") boolean debugMode,
            @JsonProperty("lastRound") boolean lastRound,
            @JsonProperty("districtsBuiltLastRound") List<DistrictCardDTO> districtsBuiltLastRound,
            @JsonProperty("currentPhase") Game.GamePhase currentPhase,
            @JsonProperty("currentTurnRank") int currentTurnRank,
            @JsonProperty("availableCharacters") List<CharacterCardDTO> availableCharacters,
            @JsonProperty("selectedPlayers") List<Integer> selectedPlayers,
            @JsonProperty("isChoosingCharacter") boolean isChoosingCharacter) {
        this.randomSeed = randomSeed;
        this.players = players;
        this.districtDeck = districtDeck;
        this.characterDeck = characterDeck;
        this.crownedPlayerId = crownedPlayerId;
        this.debugMode = debugMode;
        this.lastRound = lastRound;
        this.districtsBuiltLastRound = districtsBuiltLastRound;
        this.currentPhase = currentPhase;
        this.currentTurnRank = currentTurnRank;
        this.availableCharacters = availableCharacters;
        this.selectedPlayers = selectedPlayers;
        this.isChoosingCharacter = isChoosingCharacter;
    }

    /** @return the game's original random seed. */
    public long getRandomSeed() {
        return randomSeed;
    }

    /** @return the list of saved player states. */
    public List<PlayerDTO> getPlayers() {
        return players;
    }

    /** @return the saved district deck state. */
    public DeckDTO getDistrictDeck() {
        return districtDeck;
    }

    /** @return the saved character deck state. */
    public CharacterDeckDTO getCharacterDeck() {
        return characterDeck;
    }

    /** @return the ID of the crowned player. */
    public int getCrownedPlayerId() {
        return crownedPlayerId;
    }

    /** @return whether debug mode is enabled. */
    public boolean isDebugMode() {
        return debugMode;
    }

    /** @return whether the last round flag was set. */
    public boolean isLastRound() {
        return lastRound;
    }

    /** @return the list of districts built last round. */
    public List<DistrictCardDTO> getDistrictsBuiltLastRound() {
        return districtsBuiltLastRound;
    }

    /** @return the current game phase. */
    public Game.GamePhase getCurrentPhase() {
        return currentPhase;
    }

    /** @return the current character turn rank. */
    public int getCurrentTurnRank() {
        return currentTurnRank;
    }

    /** @return the list of character cards available for selection. */
    public List<CharacterCardDTO> getAvailableCharacters() {
        return availableCharacters;
    }

    /** @return the list of player IDs who have selected characters. */
    public List<Integer> getSelectedPlayers() {
        return selectedPlayers;
    }

    /** @return whether the game is currently in character selection. */
    public boolean isChoosingCharacter() {
        return isChoosingCharacter;
    }


    /**
     * DTO for representing a player's state in the saved game.
     */
    public static class PlayerDTO {
        private final int id;
        private final List<DistrictCardDTO> hand;
        private final List<DistrictCardDTO> city;
        private final int gold;
        private final CharacterCardDTO character;
        private final boolean assassinated;
        private final int districtsBuiltThisTurn;
        private final int buildLimit;
        private final boolean hasTakenTurn;

        /**
         * Constructs a new PlayerDTO.
         *
         * @param id the player ID
         * @param hand the list of district cards in the player's hand
         * @param city the list of district cards in the player's city
         * @param gold the player's current gold
         * @param character the character card assigned to the player
         * @param assassinated whether the player is assassinated
         * @param districtsBuiltThisTurn number of districts built this turn
         * @param buildLimit the current build limit
         * @param hasTakenTurn whether the player has completed their turn
         */
        @JsonCreator
        public PlayerDTO(
                @JsonProperty("id") int id,
                @JsonProperty("hand") List<DistrictCardDTO> hand,
                @JsonProperty("city") List<DistrictCardDTO> city,
                @JsonProperty("gold") int gold,
                @JsonProperty("character") CharacterCardDTO character,
                @JsonProperty("assassinated") boolean assassinated,
                @JsonProperty("districtsBuiltThisTurn") int districtsBuiltThisTurn,
                @JsonProperty("buildLimit") int buildLimit,
                @JsonProperty("hasTakenTurn") boolean hasTakenTurn) {
            this.id = id;
            this.hand = hand;
            this.city = city;
            this.gold = gold;
            this.character = character;
            this.assassinated = assassinated;
            this.districtsBuiltThisTurn = districtsBuiltThisTurn;
            this.buildLimit = buildLimit;
            this.hasTakenTurn = hasTakenTurn;
        }

        /** @return the player ID. */
        public int getId() {
            return id;
        }

        /** @return the district cards in the player's hand. */
        public List<DistrictCardDTO> getHand() {
            return hand;
        }

        /** @return the district cards built in the player's city. */
        public List<DistrictCardDTO> getCity() {
            return city;
        }

        /** @return the amount of gold the player has. */
        public int getGold() {
            return gold;
        }

        /** @return the character assigned to the player. */
        public CharacterCardDTO getCharacter() {
            return character;
        }

        /** @return whether the player was assassinated this round. */
        public boolean isAssassinated() {
            return assassinated;
        }

        /** @return whether the player was assassinated this round. */
        public int getDistrictsBuiltThisTurn() {
            return districtsBuiltThisTurn;
        }

        /** @return the maximum number of districts the player can build this turn. */
        public int getBuildLimit() {
            return buildLimit;
        }

        /** @return whether the player has taken their turn. */
        public boolean hasTakenTurn() {
            return hasTakenTurn;
        }
    }


    /**
     * DTO for representing a district card in the saved game.
     */
    public static class DistrictCardDTO {
        private final String name;
        private final String color;
        private final int cost;
        private final int points;

        /**
         * Constructs a DistrictCardDTO.
         *
         * @param name the name of the district card
         * @param color the color of the district card (e.g., "red", "blue")
         * @param cost the cost to build the district
         * @param points the point value of the district at the end of the game
         */
        @JsonCreator
        public DistrictCardDTO(
                @JsonProperty("name") String name,
                @JsonProperty("color") String color,
                @JsonProperty("cost") int cost,
                @JsonProperty("points") int points) {
            this.name = name;
            this.color = color;
            this.cost = cost;
            this.points = points;
        }

        /** @return the name of the district card. */
        public String getName() {
            return name;
        }

        /** @return the color of the district card. */
        public String getColor() {
            return color;
        }

        /** @return the cost to build the district. */
        public int getCost() {
            return cost;
        }

        /** @return the point value of the district. */
        public int getPoints() {
            return points;
        }
    }

    /**
     * DTO for representing a character card in the saved game.
     */
    public static class CharacterCardDTO {
        private final String name;
        private final int rank;

        /**
         * Constructs a CharacterCardDTO.
         *
         * @param name the name of the character (e.g., "Assassin", "King")
         * @param rank the rank/turn order of the character (1–8)
         */
        @JsonCreator
        public CharacterCardDTO(
                @JsonProperty("name") String name,
                @JsonProperty("rank") int rank) {
            this.name = name;
            this.rank = rank;
        }

        /** @return the name of the character. */
        public String getName() {
            return name;
        }

        /** @return the rank of the character. */
        public int getRank() {
            return rank;
        }
    }

    /**
     * DTO for representing a deck of district cards in the saved game state.
     */
    public static class DeckDTO {
        private final List<DistrictCardDTO> cards;

        /**
         * Constructs a DeckDTO with a list of district cards.
         *
         * @param cards the list of district card DTOs
         */
        @JsonCreator
        public DeckDTO(@JsonProperty("cards") List<DistrictCardDTO> cards) {
            this.cards = cards;
        }

        /**
         * Returns the saved district deck state.
         *
         * @return the list of district card DTOs
         */
        public List<DistrictCardDTO> getCards() {
            return cards;
        }
    }

    /**
     * DTO for CharacterDeck.
     */
    public static class CharacterDeckDTO {
        private final List<CharacterCardDTO> cards;
        private final CharacterCardDTO stolenCharacter;
        private final CharacterCardDTO faceDownDiscard;

        /**
         * Constructs a CharacterDeckDTO.
         *
         * @param cards the list of character card DTOs
         * @param stolenCharacter the character that was stolen, if any
         * @param faceDownDiscard the face-down discarded character card
         */
        @JsonCreator
        public CharacterDeckDTO(
                @JsonProperty("cards") List<CharacterCardDTO> cards,
                @JsonProperty("stolenCharacter") CharacterCardDTO stolenCharacter,
                @JsonProperty("faceDownDiscard") CharacterCardDTO faceDownDiscard) {
            this.cards = cards;
            this.stolenCharacter = stolenCharacter;
            this.faceDownDiscard = faceDownDiscard;
        }

        /**
         * Returns the saved character deck.
         *
         * @return the list of character card DTOs
         */
        public List<CharacterCardDTO> getCards() {
            return cards;
        }

        /**
         * Returns the stolen character, if any.
         *
         * @return the stolen character card DTO
         */
        public CharacterCardDTO getStolenCharacter() {
            return stolenCharacter;
        }

        /**
         * Returns the face-down discarded character.
         *
         * @return the discarded character card DTO
         */
        public CharacterCardDTO getFaceDownDiscard() {
            return faceDownDiscard;
        }
    }
}