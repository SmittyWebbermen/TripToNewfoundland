/* Tyler C Smith */

/** Trade with the old woman in the village to get the crowbar. */
public class Tomatoes extends Item {
	private static final long serialVersionUID = 1L;

	private boolean traded;

	public Tomatoes() {
		super("tomatoes");
		traded = false;
	}

	@Override
	public void use() {
		if (!Game.getCurrentRoom().getName().equals("Abandoned Village")) {
			Game.print("You're not hungry enough to eat these. Maybe someone else wants them.");
		} else if (traded) {
			Game.print("The old woman already traded with you.");
		} else {
			traded = true;
			Game.addInventoryItem(new Crowbar());
			Game.print("You offer the old woman some tomatoes. She smiles and hands you a crowbar.");
		}
	}
}
