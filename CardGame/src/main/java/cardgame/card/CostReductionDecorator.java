package cardgame.card;

public class CostReductionDecorator extends CardDecorator {
    private final int reduction;

    public CostReductionDecorator(Card wrappedCard, int reduction) {
        super(wrappedCard);
        if (reduction <= 0) {
            throw new IllegalArgumentException("Cost reduction must be positive.");
        }
        this.reduction = reduction;
    }

    public int getReduction() {
        return reduction;
    }

    @Override
    public String getName() {
        return wrappedCard.getName() + "+";
    }

    @Override
    public int getCost() {
        return Math.max(0, wrappedCard.getCost() - reduction);
    }

    @Override
    public String getDescription() {
        return wrappedCard.getDescription() + " [-" + reduction + " Cost]";
    }

    @Override
    public Card copy() {
        return new CostReductionDecorator(wrappedCard.copy(), reduction);
    }
}