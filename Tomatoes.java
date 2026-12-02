/* Tyler C Smith */

// Give these to the old woman for the crowbar
public class Tomatoes extends Item {
	private static final long serialVersionUID = 1L;

	public Tomatoes() {
		super("tomatoes");
	}

	@Override
	public void use() {
		Game.print("You're not hungry enough to eat these. Maybe someone in the village wants them.");
	}
}
