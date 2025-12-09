package yatwinkle.client.service.render.builders.states;

import yatwinkle.client.helper.render.FColor;

public record QuadColorState(int color1, int color2, int color3, int color4) {

	public static final QuadColorState TRANSPARENT = new QuadColorState(0, 0, 0, 0);
	public static final QuadColorState WHITE = new QuadColorState(-1, -1, -1, -1);

	public QuadColorState(FColor color1, FColor color2, FColor color3, FColor color4) {
		this(color1.getRGB(), color2.getRGB(), color3.getRGB(), color4.getRGB());
	}

    public QuadColorState(FColor color) {
		this(color, color, color, color);
	}
	
	public QuadColorState(int color) {
		this(color, color, color, color);
	}
}