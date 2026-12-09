package bolha;

import java.awt.Color;

/**
 * Enumeração com as cores possíveis para uma bolha. Cada cor tem também uma
 * Color associada. O último elemento é a cor para as bolhas que, por natureza,
 * não possuem cor, como a rocha ou a aparafusada.
 */
public enum Cor {

	AZUl(new Color(80, 125, 250)), VERDE(new Color(50, 210, 70)), AMARELO(new Color(240, 240, 20)),
	CIANO(new Color(30, 200, 230)), VERMELHO(new Color(240, 60, 20)),
	ROSA(new Color(250, 70, 210)), SEM_COR(Color.BLACK);

	Cor(Color c) {
		color = c;
	}

	private Color color;

	public Color getColor() {
		return color;
	}
}
