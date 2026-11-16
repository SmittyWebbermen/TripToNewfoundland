/* Tyler C Smith */

/** Just for fun: a very old jar from the cellar. */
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
}
