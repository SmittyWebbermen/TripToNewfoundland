/* Tyler C Smith */

// Secret: search it to find the ghost sheet
public class Scarecrow extends Item {
	private static final long serialVersionUID = 1L;
	private boolean searched;

	public Scarecrow() {
		super("scarecrow", true);
	}

	@Override
	public void uniqueCommand(String command) {
		if (!command.equals("search")) {
			super.uniqueCommand(command);
		} else if (searched) {
			Game.print("Just straw now.");
		} else {
			searched = true;
			Game.getCurrentRoom().addItem(new Sheet());
			Game.print("You dig through the scarecrow's stuffing and pull out an old white sheet. It has two eye holes cut in it.");
		}
	}
}
