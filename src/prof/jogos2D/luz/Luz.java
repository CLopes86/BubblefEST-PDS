package prof.jogos2D.luz;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;

public interface Luz {

	Point posicao();

	int altura();

	Color cor();

	int intensidade();

	int alcance();

	void processaPoligonoAssente(Graphics2D g, float[] pCima, int altura);

	void processaPoligonoSuspenso(Graphics2D g, float[] poligono, int altura, int espessura);
}
