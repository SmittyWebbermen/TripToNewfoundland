/* Tyler C Smith */

// Prize from the dance party. Looks great, does nothing.
public class StyleItem extends Item {
	private static final long serialVersionUID = 1L;

	public StyleItem(String name) {
		super(name);
	}

	@Override
	public void uniqueCommand(String command) {
		if (!command.equals("wear")) {
			super.uniqueCommand(command);
		} else if (!Game.hasItem(this)) {
			Game.print("Pick it up first.");
		} else {
			Game.addFlag("styled");
			Game.print("You put on the " + getName() + ". You look fabulous. It does absolutely nothing.");
		}
	}
}
