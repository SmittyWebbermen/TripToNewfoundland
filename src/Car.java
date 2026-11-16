/* Tyler C Smith */

/** The rusted car on the road. Open it to find something in the trunk. */
public class Car extends Item {
	private static final long serialVersionUID = 1L;

	private boolean isOpen;
	private boolean searched;

	public Car() {
		super("car", true);   // heavy
		isOpen = false;
		searched = false;
	}

	@Override
	public void open() {
		if (isOpen) {
			Game.print("The trunk is already open.");
		} else if (!searched) {
			isOpen = true;
			searched = true;
			Game.getCurrentRoom().addItem(new Item("cassette"));
			Game.print("You pop the rusty trunk. Inside is an old cassette tape labeled \"Road Trip Mix.\"");
		} else {
			isOpen = true;
			Game.print("You open the trunk. It's empty now.");
		}
	}

	@Override
	public void close() {
		if (!isOpen) {
			Game.print("The trunk is already closed.");
		} else {
			isOpen = false;
			Game.print("You slam the trunk shut.");
		}
	}
}
