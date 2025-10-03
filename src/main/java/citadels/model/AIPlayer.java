package citadels.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

/**
 * Represents a computer-controlled player in the Citadels game.
 */
public class AIPlayer extends Player {
    private final Random random;

    /**
     * Constructs an AIPlayer with the given ID, game context, and random seed.
     *
     * @param id     The player's ID.
     * @param game   The current game instance.
     * @param random The random number generator for decision-making.
     */
    public AIPlayer(int id, Game game, Random random) {
        super(id, game);
        this.random = random;
    }

    /**
     * Selects the best character based on evaluation heuristics.
     *
     * @param available The list of available character cards.
     * @return The selected character card, or null if none are available.
     */
    @Override
    public CharacterCard chooseCharacter(List<CharacterCard> available) {
        if (available.isEmpty()) {
            if (game.isDebugMode()) {
                System.out.println("Debug: Player " + id + " has no characters to choose from.");
            }
            return null;
        }
    
        // Log status AI và available list when debugging
        if (game.isDebugMode()) {
            System.out.println("Debug: Player " + id + " state: gold=" + gold + ", hand=" + hand.size() +
                ", city=" + city.stream().map(d -> d.getName() + "[" + d.getColor() + "]").collect(Collectors.joining(", ")));
            System.out.println("Debug: Player " + id + " choosing from: " +
                available.stream().map(CharacterCard::getName).collect(Collectors.joining(", ")));
        }

        // Assess strategic options
        CharacterCard bestChoice = null;
        double bestScore = -1;
    
        for (CharacterCard card : available) {
            double score = evaluateCharacter(card);
            if (game.isDebugMode()) {
                System.out.println("Debug: Player " + id + " evaluated " + card.getName() + " with score " + score);
            }

            // Find the character with the highest score
            if (score > bestScore) {
                bestScore = score;
                bestChoice = card;
            }
        }
    
        if (bestChoice != null) {
            available.remove(bestChoice);
            setCharacter(bestChoice);
            if (game.isDebugMode()) {
                System.out.println("Debug: Player " + id + " chose character " + bestChoice.getName());
            }
            return bestChoice;
        }
    
        if (game.isDebugMode()) {
            System.out.println("Debug: Player " + id + " failed to choose a character.");
        }
        return null;
    }

    /**
     * Evaluates a character card based on strategic heuristics.
     *
     * @param card The character card to evaluate.
     * @return The calculated score of the card.
     */
    private double evaluateCharacter(CharacterCard card) {
        double score = 0.0;

        // Prioritize Merchant if low on gold ( < 3), especially with no districts built
        if (card.getType() == CharacterType.MERCHANT && gold < 3) {
            score += city.isEmpty() ? 8.0 : 6.0; // Điểm cao hơn nếu chưa có quận
        }

        // Prioritize Architect if enough gold and cards to accelerate city building
        if (card.getType() == CharacterType.ARCHITECT && gold >= 6 && hand.size() >= 2) {
            score += 6.0; // High score to leveraging building ability
        }

        // Prioritize Warlord if an opponent has nearly completed their city
        if (card.getType() == CharacterType.WARLORD && game.getPlayers().stream()
                .anyMatch(p -> p.getCity().size() >= 6 && p != this)) {
            score += 4.0; // Moderate score to deter strong opponents
        }

        // Prioritize Assassin to stop a strong opponent with many districts or gold
        if (card.getType() == CharacterType.ASSASSIN && game.getPlayers().stream()
                .anyMatch(p -> (p.getCity().size() >= 5 || p.getGold() >= 6) && p != this)) {
            score += 5.0; //High score to target strong opponents
        }

        // Prioritize Thief if an opponent has a lot of gold or AI is low on gold
        if (card.getType() == CharacterType.THIEF && (gold < 3 || game.getPlayers().stream()
                .anyMatch(p -> p.getGold() >= 4 && p != this))) {
            score += gold < 3 ? 5.5 : 5.0; // Higher score if lack of gold
        }

        // Prioritize Bishop if many BLUE districts or threat from Warlord exists
        if (card.getType() == CharacterType.BISHOP) {
            long blueDistrictCount = city.stream()
                    .filter(district -> district.getColor() == Color.BLUE)
                    .count();
            boolean warlordThreat = game.getPlayers().stream()
                    .anyMatch(p -> p.getGold() >= 5 && p != this);
            score += blueDistrictCount * 1.5; // 1.5 for each BLUE districts
            if (warlordThreat) {
                score += 2.0; // Add more points if there is threat from Warlord
            }
        }

        // Prioritize characters that match the city's dominant color (e.g,, YELLOW districts will prioritise King)
        Color characterColor = card.getCharacterColor();
        if (characterColor != null) {
            long matchingColorCount = city.stream()
                    .filter(district -> district.getColor() == characterColor)
                    .count();
            score += Math.min(matchingColorCount * 1.0, 5.0); // 1.0 điểm mỗi quận, tối đa 5.0 để cân bằng
        }

        // Prefer King if AI does not hold the crown to choose first in the next round, but this is placed after other criteria
        if (card.getType() == CharacterType.KING && game.getCrownedPlayer() != this) {
            score += 3.0; // Lower score to prioritize characters with more concrete benefits
        }

        // Add random points to avoid picking the same card when scores are equal
        score += random.nextDouble(0.1, 0.3);

        return score;
    }

    /**
     * Executes the AI's turn, including resource collection and building.
     */
    @Override
    public void takeTurn() {
        super.takeTurn();
        // Always collect resources during the turn, regardless of special character
        chooseResources();
        buildDistrict();
    }

    /** Chooses whether to collect gold or draw cards based on current state. */
    private void chooseResources() {
        if (gold < 3 || hand.size() >= 4) {
            addGold(2);
            System.out.println("Player " + id + " collected 2 gold");
        } else {
            drawAndChooseCard();
        }
    }

    /** Draws cards and selects the cheapest one. Handles Library and Observatory logic. */
    private void drawAndChooseCard() {
        List<DistrictCard> drawnCards = new ArrayList<>();
        boolean hasLibrary = city.stream().anyMatch(d -> d.getName().equals("Library"));
        boolean hasObservatory = city.stream().anyMatch(d -> d.getName().equals("Observatory"));
        int numCardsToDraw = hasObservatory ? 3 : 2;

        for (int i = 0; i < numCardsToDraw; i++) {
            DistrictCard card = game.getDistrictDeck().draw();
            if (card != null) {
                drawnCards.add(card);
            }
        }

        if (drawnCards.isEmpty()) {
            return;
        }

        DistrictCard chosenCard = drawnCards.stream()
                .min((c1, c2) -> Integer.compare(c1.getCost(), c2.getCost()))
                .orElse(drawnCards.get(random.nextInt(drawnCards.size())));
        addCardToHand(chosenCard);
        drawnCards.remove(chosenCard);
        if (hasLibrary) {
            drawnCards.forEach(this::addCardToHand);
        } else {
            drawnCards.forEach(card -> game.getDistrictDeck().returnToBottom(card));
        }
    }

    /** Builds districts in the AI’s city, prioritizing affordable and unique ones. */
    private void buildDistrict() {
        int maxBuilds = getBuildLimit();
        while (districtsBuiltThisTurn < maxBuilds && !hand.isEmpty()) {
            DistrictCard cardToBuild = null;
            int cardIndex = -1;
            int maxCost = Integer.MIN_VALUE;

            for (int i = 0; i < hand.size(); i++) {
                DistrictCard card = hand.get(i);
                int cost = card.getCost();
                if (city.stream().anyMatch(d -> d.getName().equals("Factory")) && card.getColor() == Color.PURPLE && !card.getName().equals("Factory")) {
                    cost = Math.max(1, cost - 1);
                }
                if (cost <= gold && cost > maxCost && !city.stream().anyMatch(d -> d.getName().equals(card.getName()) && !city.stream().anyMatch(c -> c.getName().equals("Quarry")))) {
                    maxCost = card.getCost();
                    cardToBuild = card;
                    cardIndex = i + 1;
                }
            }

            if (cardToBuild != null) {
                buildDistrict(cardIndex);
                System.out.println("Player " + id + " built a " + cardToBuild.getName() + " [" + cardToBuild.getColor().toString().toLowerCase() + cardToBuild.getCost() + "] in their city.");
            } else {
                break;
            }
        }
    }
}