/* Tyler C Smith */

/** KEY #2: lights the way into the cave from the Woods. */
public class Lantern extends Item {
	private static final long serialVersionUID = 1L;

	private boolean lit;

	public Lantern() {
		super("lantern");
		lit = false;
	}

	@Override
	public void use() {
		if (Game.getCurrentRoom().getName().equals("Woods")) {
			if (lit) {
				Game.print("The lantern is already lit.");
			} else {
				Game.getCurrentRoom().getExit(3).setLocked(false);   // 3 = south (the Cave)
				lit = true;
				Game.print("You light the lantern. Now you can see your way into the cave.");
			}
		} else {
			Game.print("It's not dark enough here to need the lantern.");
		}
	}
}
