package prof.jogos2D.luz;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.geom.Point2D;
import java.util.Vector;

import prof.jogos2D.util.Vector2D;

public class LuzOmnidirecional implements Luz {

	private int intensidade;
	private Point posicao;
	private int altura;
	private Color cor;

	public LuzOmnidirecional(Point posicao, int altura, Color cor, int intensidade) {
		this.intensidade = intensidade;
		this.posicao = posicao;
		this.altura = altura;
		this.cor = cor;
	}

	@Override
	public void processaPoligonoAssente(Graphics2D g, float[] poligono, int altura) {
		if (poligono.length < 4)
			return;
		boolean fazSombra[] = new boolean[poligono.length / 2];
		Vector2D dirLuzPonto[] = new Vector2D[poligono.length / 2];
		for (int i = 0; i < poligono.length; i += 2) {
			int j = i + 2 < poligono.length ? i + 2 : 0;
			Vector2D v = new Vector2D(posicao(), new Point2D.Float(poligono[i], poligono[i + 1]));
			Vector2D normal = new Vector2D(poligono[j + 1] - poligono[i + 1], poligono[i] - poligono[j]);
			fazSombra[i / 2] = v.produtoInterno(normal) > 0;
			dirLuzPonto[i / 2] = v;
			// System.out
			// .println("face " + (i / 2) + ": " + poligono[i] + "," + poligono[i + 1] + " -
			// " + poligono[j] + ","
			// + poligono[j + 1] + " sombra: " + fazSombra[i / 2]);
			// System.out.println("luz->ponto: " + v + " normal: " + normal + " prod.
			// interno: " + (v
			// .produtoInterno(normal)));
		}
		int primeiroSombra = -1, primeiroAposSombra = -1;
		for (int i = 0; i < fazSombra.length; i++) {
			int j = i + 1 < fazSombra.length ? i + 1 : 0;
			if (fazSombra[i] && fazSombra[j]) // são iguais? segue
				continue;
			if (!fazSombra[i] && fazSombra[j]) // esta está de frente e a próxima não
				primeiroSombra = j; // o início da próxima é o primeiro vértice da sombra;
			if (fazSombra[i] && !fazSombra[j]) // esta face está na sombra e a próxima não
				primeiroAposSombra = j; // o início da próxima é o último vértice da sombra
		}
		if (primeiroSombra == -1 || primeiroAposSombra == -1)
			return;
		int numFacesSombra = primeiroAposSombra > primeiroSombra ? primeiroAposSombra - primeiroSombra
				: fazSombra.length + primeiroAposSombra - primeiroSombra;
		int xs[] = new int[4];
		int ys[] = new int[4];
		g.setColor(Color.BLACK);
		// System.out
		// .println("1fs: " + primeiroSombra + " 1fas: " + primeiroAposSombra + "
		// numFaces: " + numFacesSombra);

		for (int i = 0; i < fazSombra.length; i++) {
			if (!fazSombra[i])
				continue;

			// ponto 1
			xs[0] = (int) poligono[i * 2];
			ys[0] = (int) poligono[i * 2 + 1];

			// ponto 2
			Vector2D v1 = dirLuzPonto[i];
			double distSombra = altura * v1.getComprimento() / (this.altura - altura);

			// System.out.print("dist: " + distSombra);
			v1 = v1.clone();
			v1.normalizar();
			xs[1] = (int) (xs[0] + v1.x * distSombra);
			ys[1] = (int) (ys[0] + v1.y * distSombra);

			// ponto 4 (sim, QUATRO)
			xs[3] = (int) poligono[(i * 2 + 2) % poligono.length];
			ys[3] = (int) poligono[(i * 2 + 3) % poligono.length];

			// ponto 3
			Vector2D v2 = dirLuzPonto[(i + 1) % dirLuzPonto.length];
			distSombra = altura * v2.getComprimento() / (this.altura - altura);
			v2 = v2.clone();
			v2.normalizar();
			xs[2] = (int) (xs[3] + v2.x * distSombra);
			ys[2] = (int) (ys[3] + v2.y * distSombra);

			// System.out.println(" dist: " + distSombra);
			// for (int p = 0; p < 4; p++)
			// System.out.print(xs[p] + "," + ys[p] + " ");
			// System.out.println();
			g.fillPolygon(xs, ys, 4);
		}

	}

	@Override
	public void processaPoligonoSuspenso(Graphics2D g, float[] poligono, int topo, int espessura) {
		if (poligono.length < 3)
			return;

		int xs[] = new int[poligono.length / 2];
		int ys[] = new int[xs.length];
		g.setColor(Color.BLACK);
		// g.setColor(Color.BLUE);
		for (int i = 0; i < xs.length; i++) {
			Vector2D v = new Vector2D(posicao().x, posicao().y, poligono[i], poligono[i + 1]);
			double distSombra = topo * v.getComprimento() / (this.altura - topo);
			v.normalizar();
			xs[i] = (int) (poligono[i * 2] + v.x * distSombra);
			ys[i] = (int) (poligono[i * 2 + 1] + v.y * distSombra);
		}
		g.fillPolygon(xs, ys, 4);

		// Color cores[] = { Color.CYAN, Color.GREEN, Color.MAGENTA, Color.PINK };
		xs = new int[4];
		ys = new int[4];
		float xp[] = new float[4];
		float yp[] = new float[4];
		float zp[] = new float[4];
		int w = poligono.length / 2;
		for (int i = 0; i < poligono.length; i += 2) {
			xp[0] = poligono[i];
			yp[0] = poligono[i + 1];
			zp[0] = topo;
			xp[3] = poligono[(i + 2) % poligono.length];
			yp[3] = poligono[(i + 3) % poligono.length];
			zp[3] = topo;
			xp[1] = xp[0];
			yp[1] = yp[0];
			zp[1] = topo - espessura;
			xp[2] = xp[3];
			yp[2] = yp[3];
			zp[2] = topo - espessura;

			for (int k = 0; k < xp.length; k++) {
				// Vector2D v = new Vector2D(posicao().x, posicao().y, xp[k], yp[k]);
				// float vu[] = new float[3];
				// vu[0] = xp[k] - posicao().x;
				// vu[1] = yp[k] - posicao().y;
				// vu[2] = zp[k] - altura();
				// double comprimento = Math.sqrt(vu[0] * vu[0] + vu[1] * vu[1] + vu[2] *
				// vu[2]);
				// double distSombra = zp[k] * comprimento / (this.altura - zp[k]);
				// vu[0] = (float) (vu[0] / comprimento);
				// vu[1] = (float) (vu[1] / comprimento);
				// vu[2] = (float) (vu[2] / comprimento);
				// v.normalizar();
				// xs[k] = (int) (xp[k] + vu[0] * distSombra);
				// ys[k] = (int) (yp[k] + vu[1] * distSombra);

				int res[] = pontoDaSombra(xp[k], yp[k], zp[k]);
				xs[k] = res[0];
				ys[k] = res[1];

				// System.out.print(" dist: " + distSombra + " ");
				// System.out.println(xs[k] + "," + ys[k] + " ");
			}
			// System.out.println();
			// g.setColor(cores[i / 2]);
			g.fillPolygon(xs, ys, 4);
		}
		// System.out.println();

	}

	private int[] pontoDaSombra(float x, float y, float z) {
		float ux = x - posicao().x;
		float uy = y - posicao().y;
		float uz = z - altura();
		double comprimento = Math.sqrt(ux * ux + uy * uy + uz * uz);
		double distSombra = z * comprimento / (this.altura - z);
		ux = (float) (ux / comprimento);
		uy = (float) (uy / comprimento);
		uz = (float) (uz / comprimento);
		int xs = (int) (x + ux * distSombra);
		int ys = (int) (y + uy * distSombra);
		int res[] = { xs, ys };
		return res;
	}

	@Override
	public Point posicao() {
		return posicao;
	}

	@Override
	public int altura() {
		return altura;
	}

	@Override
	public Color cor() {
		return cor;
	}

	@Override
	public int intensidade() {
		return intensidade;
	}

	@Override
	public int alcance() {
		return Integer.MAX_VALUE;
	}
}
