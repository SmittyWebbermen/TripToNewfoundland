/* Tyler C Smith */

// Throw it at the bandits to sneak by
public class Jar extends Item {
	private static final long serialVersionUID = 1L;

	private boolean isOpen;

	public Jar() {
		super("jar");
		isOpen = false;
	}

	@Override
	public void open() {
		if (isOpen) {
			Game.print("The jar is already open. Please close it.");
		} else {
			isOpen = true;
			Game.print("You open the jar. The smell is horrible. That was a mistake.");
		}
	}

	@Override
	public void close() {
		if (!isOpen) {
			Game.print("The jar is already closed.");
		} else {
			isOpen = false;
			Game.print("You close the jar. You can breathe again.");
		}
	}

	@Override
	public void uniqueCommand(String command) {
		if (!command.equals("throw")) {
			super.uniqueCommand(command);
			return;
		}
		if (!Game.hasItem(this)) {
			Game.print("Pick it up first.");
			return;
		}
		Game.removeInventoryItem(this);
		NPC npc = Game.getCurrentRoom().getNPC("bandits");
		if (npc instanceof Enemy && !((Enemy) npc).isGone()) {
			((Enemy) npc).distract();
			Game.addFlag("banditsJarred");
			Game.print("The jar smashes by the fire. The bandits gag and stumble deeper into the cave. The way up is clear.");
		} else {
			Game.print("The jar smashes. The smell is awful, but nobody is here to bother.");
		}
	}
}
