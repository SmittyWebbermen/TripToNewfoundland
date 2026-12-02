/* Tyler C Smith */

// Blocks the cave. Fight it or feed it the bread.
public class Bear extends Enemy {
	private static final long serialVersionUID = 1L;

	public Bear() {
		super("bear", 90, 8, 16, 3);   // 3 = south (the Cave)
	}

	@Override
	public void talk() {
		say("GRRRRRR.");
	}

	@Override
	public void giveItem(Item item) {
		if (item.getName().equals("bread") && !isGone()) {
			Game.removeInventoryItem(item);
			distract();
			Game.addFlag("bearFed");
			Game.print("You toss the bread into the trees. The bear chases after it. The path south is clear.");
		} else {
			super.giveItem(item);
		}
	}

	@Override public String arriveText() { return "A huge black bear paces in front of the cave to the south."; }
	@Override public String blockText() { return "The bear rears up and roars. You're not getting past it."; }
	@Override public String hitText(int damage) { return "The bear swipes you for " + damage + "."; }
	@Override public String winText() { return "The bear staggers, then flees into the woods. The path south is clear."; }
	@Override public String loseText() { return "The bear knocks you to the ground. You don't get back up."; }
	@Override public String goneText() { return "The bear is long gone."; }
	@Override public String scareText() { return "The bear sees a ghost, yelps like a puppy and bolts into the trees. The path south is clear."; }
}
