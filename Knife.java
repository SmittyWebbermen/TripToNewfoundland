/* Tyler C Smith */

// Best weapon. Prank: carve the village sign.
public class Knife extends Item {
	private static final long serialVersionUID = 1L;

	public Knife() {
		super("knife");
	}

	@Override
	public int getDamage() {
		return Game.randomInt(12, 20);
	}

	@Override
	public void use() {
		if (!Game.getCurrentRoom().getName().equals("Abandoned Village")) {
			Game.print("You test the edge. Ow. Yep, it's sharp.");
		} else if (Game.hasFlag("carved")) {
			Game.print("You already left your mark.");
		} else {
			Game.addFlag("carved");
			Game.print("You carve \"JK COME ON IN\" under the TURN BACK sign. Somewhere, a curtain twitches.");
		}
	}
}
