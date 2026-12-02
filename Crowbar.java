/* Tyler C Smith */

// KEY #1: opens the cellar, decent weapon
public class Crowbar extends Item {
	private static final long serialVersionUID = 1L;

	private boolean usedCrowbar;

	public Crowbar() {
		super("crowbar");
		usedCrowbar = false;
	}

	@Override
	public void use() {
		if (Game.getCurrentRoom().getName().equals("Home")) {
			if (usedCrowbar) {
				Game.print("The cellar door is already open.");
			} else {
				Game.getCurrentRoom().getExit(5).setLocked(false);   // 5 = down (the Cellar)
				usedCrowbar = true;
				Game.print("You jam the crowbar under the cellar door and pull. CRACK. The door swings open.");
			}
		} else {
			Game.print("There's nothing to pry open here.");
		}
	}

	@Override
	public int getDamage() {
		return Game.randomInt(8, 14);
	}
}
