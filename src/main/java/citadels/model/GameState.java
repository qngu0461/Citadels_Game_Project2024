package citadels.model;

import citadels.abilities.DistrictAbility;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import citadels.abilities.CharacterAbilityFactory;
import citadels.abilities.DistrictAbilityFactory;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Manages the serializable game state for saving and loading the Citadels game.
 */
public class GameState {
    private final Game game;
    private final ObjectMapper mapper;
    private List<CharacterCard> availableCharacters;
    private List<Integer> selectedPlayers;
    private boolean isChoosingCharacter;

    /**
     * Constructs a GameState linked to the current game.
     *
     * @param game the game instance
     */
    public GameState(Game game) {
        this.game = game;
        this.mapper = new ObjectMapper();
        this.mapper.enable(SerializationFeature.INDENT_OUTPUT);
        this.mapper.configure(SerializationFeature.FAIL_ON_EMPTY_BEANS, false);
        this.availableCharacters = new ArrayList<>();
        this.selectedPlayers = new ArrayList<>();
        this.isChoosingCharacter = false;
    }

    /**
     * Saves the current game state to a JSON file.
     *
     * @param filename the name of the file to save to
     */
    public void save(String filename) {
        try {
            List<GameStateDTO.PlayerDTO> playerDTOs = new ArrayList<>();
            for (Player player : game.getPlayers()) {
                if (player == null) {
                    System.out.println("Warning: Encountered null player while saving.");
                    continue;
                }

                // Serialize player's hand
                List<GameStateDTO.DistrictCardDTO> handDTOs = new ArrayList<>();
                for (DistrictCard card : player.getHand()) {
                    if (card != null) {
                        handDTOs.add(new GameStateDTO.DistrictCardDTO(
                                card.getName(), card.getColor().toString(), card.getCost(), card.getPoints()));
                    }
                }

                // Serialize player's city
                List<GameStateDTO.DistrictCardDTO> cityDTOs = new ArrayList<>();
                for (DistrictCard card : player.getCity()) {
                    if (card != null) {
                        cityDTOs.add(new GameStateDTO.DistrictCardDTO(
                                card.getName(), card.getColor().toString(), card.getCost(), card.getPoints()));
                    }
                }

                // Serialize character
                GameStateDTO.CharacterCardDTO characterDTO = player.getCharacter() != null ?
                        new GameStateDTO.CharacterCardDTO(player.getCharacter().getName(), player.getCharacter().getRank())
                        : null;

                // Create player DTO
                GameStateDTO.PlayerDTO playerDTO = new GameStateDTO.PlayerDTO(
                        player.getId(), handDTOs, cityDTOs, player.getGold(), characterDTO,
                        player.isAssassinated(), player.getDistrictsBuiltThisTurn(), player.getBuildLimit(),
                        player.hasTakenTurn());
                playerDTOs.add(playerDTO);
            }

            // Serialize district deck
            List<GameStateDTO.DistrictCardDTO> districtDeckDTOs = new ArrayList<>();
            for (DistrictCard card : game.getDistrictDeck().getCards()) {
                if (card != null) {
                    districtDeckDTOs.add(new GameStateDTO.DistrictCardDTO(card.getName(), card.getColor().toString(), card.getCost(), card.getPoints()));
                }
            }
            GameStateDTO.DeckDTO districtDeckDTO = new GameStateDTO.DeckDTO(districtDeckDTOs);

            // Serialize character deck
            List<GameStateDTO.CharacterCardDTO> characterDeckCardsDTO = new ArrayList<>();
            for (CharacterCard card : game.getCharacterDeck().getCards()) {
                if (card != null) {
                    characterDeckCardsDTO.add(new GameStateDTO.CharacterCardDTO(card.getName(), card.getRank()));
                }
            }
            CharacterCard stolen = ((CharacterDeck) game.getCharacterDeck()).getStolenCharacter();
            GameStateDTO.CharacterCardDTO stolenDTO = stolen != null ? new GameStateDTO.CharacterCardDTO(stolen.getName(), stolen.getRank()) : null;
            CharacterCard faceDown = ((CharacterDeck) game.getCharacterDeck()).getFaceDownDiscard();
            GameStateDTO.CharacterCardDTO faceDownDTO = faceDown != null ? new GameStateDTO.CharacterCardDTO(faceDown.getName(), faceDown.getRank()) : null;
            GameStateDTO.CharacterDeckDTO characterDeckDTO = new GameStateDTO.CharacterDeckDTO(characterDeckCardsDTO, stolenDTO, faceDownDTO);

            // Serialize districts built last round
            List<GameStateDTO.DistrictCardDTO> districtsBuiltDTOs = new ArrayList<>();
            for (DistrictCard card : game.getDistrictsBuiltLastRound()) {
                if (card != null) {
                    districtsBuiltDTOs.add(new GameStateDTO.DistrictCardDTO(card.getName(), card.getColor().toString(), card.getCost(), card.getPoints()));
                }
            }

            // Serialize currently available characters
            List<GameStateDTO.CharacterCardDTO> availableCharactersDTO = new ArrayList<>();
            for (CharacterCard card : availableCharacters) {
                if (card != null) {
                    availableCharactersDTO.add(new GameStateDTO.CharacterCardDTO(card.getName(), card.getRank()));
                }
            }

            // Construct final GameStateDTO
            GameStateDTO gameStateDTO = new GameStateDTO(
                    game.getRandomSeed(), playerDTOs, districtDeckDTO, characterDeckDTO,
                    game.getCrownedPlayer() != null ? game.getCrownedPlayer().getId() : -1,
                    game.isDebugMode(), game.isLastRound(), districtsBuiltDTOs,
                    game.getCurrentPhase(), game.getCurrentTurnRank(),
                    availableCharactersDTO, selectedPlayers, isChoosingCharacter);

            mapper.writeValue(new File(filename), gameStateDTO);
        } catch (IOException e) {
            System.err.println("Error saving game state to " + filename + ": " + e.getMessage());
        } catch (Exception e) {
            System.err.println("Unexpected error while saving game state to " + filename + ": " + e.getMessage());
        }
    }

    /**
     * Loads the game state from a specified JSON file.
     * Restores players, decks, character selection, and round progress.
     *
     * @param filename the file path to load the game state from
     */
    public void load(String filename) {
        try {
            File file = new File(filename);
            if (!file.exists()) {
                System.out.println("Save file " + filename + " does not exist. Starting a new game.");
                return;
            }

            GameStateDTO gameStateDTO = mapper.readValue(file, GameStateDTO.class);

            // Restore basic game settings
            game.setDebugMode(gameStateDTO.isDebugMode());
            game.setLastRound(gameStateDTO.isLastRound());
            game.setCurrentPhase(gameStateDTO.getCurrentPhase());
            game.setCurrentTurnRank(gameStateDTO.getCurrentTurnRank());

            List<GameStateDTO.PlayerDTO> playerDTOs = gameStateDTO.getPlayers();
            int numPlayers = playerDTOs != null ? playerDTOs.size() : 0;

            game.getPlayers().clear();
            if (numPlayers < 4 || numPlayers > 7) {
                System.out.println("Invalid number of players in saved game (" + numPlayers + "). Starting a new game.");
                return;
            }

            game.getPlayers().add(new HumanPlayer(1, game));
            for (int i = 2; i <= numPlayers; i++) {
                game.getPlayers().add(new AIPlayer(i, game, new java.util.Random(gameStateDTO.getRandomSeed())));
            }

            int crownedPlayerId = gameStateDTO.getCrownedPlayerId();
            if (crownedPlayerId != -1) {
                boolean found = false;
                for (Player p : game.getPlayers()) {
                    if (p.getId() == crownedPlayerId) {
                        game.setCrownedPlayer(p);
                        found = true;
                        break;
                    }
                }
                if (!found) {
                    System.out.println("Crowned player ID " + crownedPlayerId + " not found in players list. Starting a new game.");
                    game.getPlayers().clear();
                    return;
                }
            }

            // Restore each player's state
            for (GameStateDTO.PlayerDTO playerDTO : playerDTOs) {
                if (playerDTO == null) {
                    System.out.println("Invalid player data in saved game. Starting a new game.");
                    game.getPlayers().clear();
                    return;
                }
                Player player = game.getPlayers().stream()
                        .filter(p -> p.getId() == playerDTO.getId())
                        .findFirst()
                        .orElse(null);
                if (player == null) {
                    System.out.println("Warning: No player found for ID " + playerDTO.getId());
                    continue;
                }

                player.addGold(-player.getGold());
                player.addGold(playerDTO.getGold());
                player.setAssassinated(playerDTO.isAssassinated());
                player.setDistrictsBuiltThisTurn(playerDTO.getDistrictsBuiltThisTurn());
                player.setBuildLimit(playerDTO.getBuildLimit());
                player.setTakenTurn(playerDTO.hasTakenTurn());

                // Restore hand
                player.clearHand();
                for (GameStateDTO.DistrictCardDTO cardDTO : playerDTO.getHand()) {
                    if (cardDTO == null || cardDTO.getName() == null || cardDTO.getColor() == null) {
                        System.out.println("Invalid card data in hand for player " + player.getId() + ": " + cardDTO);
                        continue;
                    }
                    Color color = Color.fromString(cardDTO.getColor());
                    if (color == null) {
                        System.out.println("Invalid color for card " + cardDTO.getName() + ": " + cardDTO.getColor());
                        continue;
                    }
                    DistrictAbility ability = color == Color.PURPLE ?
                            DistrictAbilityFactory.createAbility(cardDTO.getName()) : null;
                    if (color == Color.PURPLE && ability == null) {
                        System.out.println("Warning: No ability found for purple card " + cardDTO.getName());
                    }
                    DistrictCard card = new DistrictCard(cardDTO.getName(), color, cardDTO.getCost(), "", ability);
                    player.addCardToHand(card);
                }

                // Restore city
                player.clearCity();
                List<GameStateDTO.DistrictCardDTO> cityCards = playerDTO.getCity();
                if (cityCards == null || cityCards.isEmpty()) {
                    System.out.println("Warning: No city cards found for player " + player.getId());
                } else {
                    System.out.println("Loading " + cityCards.size() + " city cards for player " + player.getId());
                    for (GameStateDTO.DistrictCardDTO cardDTO : cityCards) {
                        try {
                            if (cardDTO == null || cardDTO.getName() == null || cardDTO.getColor() == null) {
                                System.out.println("Invalid card data for player " + player.getId() + ": " + cardDTO);
                                continue;
                            }
                            Color color = Color.fromString(cardDTO.getColor());
                            if (color == null) {
                                System.out.println("Invalid color for card " + cardDTO.getName() + ": " + cardDTO.getColor());
                                continue;
                            }
                            DistrictAbility ability = color == Color.PURPLE ?
                                    DistrictAbilityFactory.createAbility(cardDTO.getName()) : null;
                            if (color == Color.PURPLE && ability == null) {
                                System.out.println("Warning: No ability found for purple card " + cardDTO.getName());
                            }
                            DistrictCard card = new DistrictCard(cardDTO.getName(), color, cardDTO.getCost(), "", ability);
                            player.addCardToCity(card);
                            System.out.println("Loaded card: " + cardDTO.getName() + ", color: " + cardDTO.getColor() + ", cost: " + cardDTO.getCost());
                        } catch (Exception e) {
                            System.out.println("Error loading card for player " + player.getId() + ": " + e.getMessage());
                        }
                    }
                    System.out.println("City loaded for player " + player.getId() + ": " + player.getCity().size() + " cards");
                }

                // Restore character
                if (playerDTO.getCharacter() != null) {
                    CharacterType type = CharacterType.fromName(playerDTO.getCharacter().getName());
                    if (type != null) {
                        player.setCharacter(new CharacterCard(type, CharacterAbilityFactory.createAbility(type)));
                    } else {
                        System.out.println("Invalid character type for player " + player.getId() + ": " + playerDTO.getCharacter().getName());
                    }
                }
            }

            // Restore deck and discard pile
            game.getDistrictDeck().clear();
            if (gameStateDTO.getDistrictDeck() != null && gameStateDTO.getDistrictDeck().getCards() != null) {
                for (GameStateDTO.DistrictCardDTO cardDTO : gameStateDTO.getDistrictDeck().getCards()) {
                    if (cardDTO == null || cardDTO.getName() == null || cardDTO.getColor() == null) {
                        System.out.println("Invalid district card data: " + cardDTO);
                        continue;
                    }
                    DistrictAbility ability = Color.fromString(cardDTO.getColor()) == Color.PURPLE ?
                            DistrictAbilityFactory.createAbility(cardDTO.getName()) : null;
                    game.getDistrictDeck().addCard(new DistrictCard(cardDTO.getName(), Color.fromString(cardDTO.getColor()), cardDTO.getCost(), "", ability));
                }
            }

            game.getCharacterDeck().clear();
            if (gameStateDTO.getCharacterDeck() != null && gameStateDTO.getCharacterDeck().getCards() != null) {
                for (GameStateDTO.CharacterCardDTO cardDTO : gameStateDTO.getCharacterDeck().getCards()) {
                    if (cardDTO == null || cardDTO.getName() == null) {
                        System.out.println("Invalid character card data: " + cardDTO);
                        continue;
                    }
                    CharacterType type = CharacterType.fromName(cardDTO.getName());
                    if (type != null) {
                        game.getCharacterDeck().addCard(new CharacterCard(type, CharacterAbilityFactory.createAbility(type)));
                    }
                }
                if (gameStateDTO.getCharacterDeck().getStolenCharacter() != null) {
                    CharacterType type = CharacterType.fromName(gameStateDTO.getCharacterDeck().getStolenCharacter().getName());
                    if (type != null) {
                        ((CharacterDeck) game.getCharacterDeck()).setStolenCharacter(new CharacterCard(type, CharacterAbilityFactory.createAbility(type)));
                    }
                }
                if (gameStateDTO.getCharacterDeck().getFaceDownDiscard() != null) {
                    CharacterType type = CharacterType.fromName(gameStateDTO.getCharacterDeck().getFaceDownDiscard().getName());
                    if (type != null) {
                        ((CharacterDeck) game.getCharacterDeck()).setFaceDownDiscard(new CharacterCard(type, CharacterAbilityFactory.createAbility(type)));
                    }
                }
            }

            // Restore districts built last round
            game.getDistrictsBuiltLastRound().clear();
            if (gameStateDTO.getDistrictsBuiltLastRound() != null) {
                for (GameStateDTO.DistrictCardDTO cardDTO : gameStateDTO.getDistrictsBuiltLastRound()) {
                    if (cardDTO == null || cardDTO.getName() == null || cardDTO.getColor() == null) {
                        System.out.println("Invalid district built last round data: " + cardDTO);
                        continue;
                    }
                    DistrictAbility ability = Color.fromString(cardDTO.getColor()) == Color.PURPLE ?
                            DistrictAbilityFactory.createAbility(cardDTO.getName()) : null;
                    game.addDistrictBuiltLastRound(new DistrictCard(cardDTO.getName(), Color.fromString(cardDTO.getColor()), cardDTO.getCost(), "", ability));
                }
            }

            // Restore available characters and selections
            availableCharacters.clear();
            if (gameStateDTO.getAvailableCharacters() != null) {
                for (GameStateDTO.CharacterCardDTO cardDTO : gameStateDTO.getAvailableCharacters()) {
                    if (cardDTO == null || cardDTO.getName() == null) {
                        System.out.println("Invalid available character data: " + cardDTO);
                        continue;
                    }
                    CharacterType type = CharacterType.fromName(cardDTO.getName());
                    if (type != null) {
                        availableCharacters.add(new CharacterCard(type, CharacterAbilityFactory.createAbility(type)));
                    }
                }
            }

            selectedPlayers.clear();
            if (gameStateDTO.getSelectedPlayers() != null) {
                selectedPlayers.addAll(gameStateDTO.getSelectedPlayers());
            }

            isChoosingCharacter = gameStateDTO.isChoosingCharacter();

        } catch (IOException e) {
            System.out.println("Error loading game state from " + filename + ": " + e.getMessage());
            game.getPlayers().clear();
        } catch (Exception e) {
            System.out.println("Unexpected error while loading game state from " + filename + ": " + e.getMessage());
            game.getPlayers().clear();
        }
    }

    /**
     * Returns the list of available character cards for selection.
     *
     * @return the list of available characters
     */
    public List<CharacterCard> getAvailableCharacters() {
        return availableCharacters;
    }

    /**
     * Sets the list of available character cards for selection.
     *
     * @param availableCharacters the list of available characters
     */
    public void setAvailableCharacters(List<CharacterCard> availableCharacters) {
        this.availableCharacters = availableCharacters;
    }

    /**
     * Returns the list of player IDs who have selected their characters.
     *
     * @return the list of selected player IDs
     */
    public List<Integer> getSelectedPlayers() {
        return selectedPlayers;
    }

    /**
     * Sets the list of player IDs who have selected their characters.
     *
     * @param selectedPlayers the list of selected player IDs
     */
    public void setSelectedPlayers(List<Integer> selectedPlayers) {
        this.selectedPlayers = selectedPlayers;
    }

    /**
     * Returns whether the game is currently in the character selection phase.
     *
     * @return true if in selection phase; false otherwise
     */
    public boolean isChoosingCharacter() {
        return isChoosingCharacter;
    }

    /**
     * Sets whether the game is currently in the character selection phase.
     *
     * @param choosingCharacter true if in selection phase; false otherwise
     */
    public void setChoosingCharacter(boolean choosingCharacter) {
        this.isChoosingCharacter = choosingCharacter;
    }
}