/* Tyler C Smith */

// Feed it to the bear, or eat it for a full heal
public class Bread extends Item {
	private static final long serialVersionUID = 1L;

	public Bread() {
		super("bread");
	}

	@Override
	public void uniqueCommand(String command) {
		if (!command.equals("eat")) {
			super.uniqueCommand(command);
		} else if (!Game.hasItem(this)) {
			Game.print("Pick it up first.");
		} else {
			Game.removeInventoryItem(this);
			Game.healPlayer();
			Game.print("You eat the bread. You feel strong again. (Health: " + Game.getHealth() + ")");
		}
	}
}
