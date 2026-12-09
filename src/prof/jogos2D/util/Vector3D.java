package prof.jogos2D.util;

import java.awt.Point;
import java.awt.geom.Point2D;
import java.awt.geom.Point2D.Double;

/**
 * Classe que representa um vetor a três dimensões
 * TODO (PROF) completar esta classe, pois está feita com base no vetor 2D e
 * ainda está muito incompleta
 * 
 * @author F. Sérgio Barbosa
 *
 */
public class Vector3D {

	public double x, y, z; // valores de x, y e z

	/**
	 * Cria um Vector3D com as respetivas componentes
	 * 
	 * @param x componente x do Vector3D
	 * @param y componente y do Vector3D
	 */
	public Vector3D(double x, double y, double z) {
		this.x = x;
		this.y = y;
		this.z = z;
	}

	/**
	 * Cria um Vetor3D que vai de inicio (x1,y1,z1) para fim (x1,y2,z2)
	 * 
	 * @param x1 coordenada x do ponto de origem
	 * @param y1 coordenada y do ponto de origem
	 * @param z1 coordenada z do ponto de origem
	 * @param x2 coordenada x do ponto de destino
	 * @param y2 coordenada y do ponto de destino
	 * @param z2 coordenada y do ponto de destino
	 */
	public Vector3D(float x1, float y1, float z1, float x2, float y2, float z2) {
		x = (x2 - x1);
		y = (y2 - y1);
		z = (z2 - z1);
	}

	/**
	 * Normaliza o vetor. Depois de normalizar o comprimento do vetor é 1.
	 */
	public void normalizar() {
		double comp = getComprimento();
		if (comp != 0) {
			x /= comp;
			y /= comp;
			z /= comp;
		}
	}

	public double getComprimento() {
		return Math.sqrt(x * x + y * y + z * z);
	}

	public double getComprimentoSqr() {
		return x * x + y * y + z * z;
	}

	/**
	 * devolve o ângulo que este vetor faz com a horizontal. O valor é entre 0 e
	 * 2*Math.PI
	 * 
	 * @return o ângulo que este vetor faz com a horizontal
	 */
	public double getAngulo() {
		double ang = Math.atan2(y, x);
		return ang < 0 ? 2 * Math.PI + ang : ang;
	}

	public double produtoInterno(Vector3D v) {
		return x * v.x + y * v.y + z * v.z;
	}

	public String toString() {
		return "(" + x + ", " + y + "," + z + ")";
	}

	public Vector3D clone() {
		return new Vector3D(x, y, z);
	}

	public void soma(Vector3D v) {
		x += v.x;
		y += v.y;
	}

	public Vector2D getSoma(Vector3D v) {
		return new Vector2D(x + v.x, y + v.y);
	}

	/*
	 * TODO estes conceitos aplicam-se a vetores 3D? Acho que não
	 * public Vector3D getOrtogonalEsquerda() {
	 * return new Vector3D(-y, x, z);
	 * }
	 * 
	 * public Vector3D getOrtogonalDireita() {
	 * return new Vector3D(y, -x, z);
	 * }
	 */

	/**
	 * aplica este vetor a um ponto, transformando-o noutro
	 * 
	 * @param pt o ponto de origem do vetor
	 * @return o ponto após a aplicação do vetor
	 */
	public Double aplicaPonto(Double pt) {
		return new Point2D.Double(pt.x + x, pt.y + y);
	}

	/**
	 * altera um ponto aplicando-lhe um deslocamento dado pelo vetor
	 * 
	 * @param p ponto a deslocar
	 */
	public void deslocaPonto(Point2D.Double p) {
		p.x += x;
		p.y += y;
	}

	public void rodar(double ang) {
		double vx = x * Math.cos(ang) - y * Math.sin(ang);
		double vy = x * Math.sin(ang) + y * Math.cos(ang);
		x = vx;
		y = vy;
	}

	public void setAngulo(double ang) {
		double modulo = getComprimento();
		x = modulo * Math.cos(ang);
		y = modulo * Math.sin(ang);
	}

	/**
	 * multiplica o vetor por um escalar
	 * 
	 * @param escalar valor a multiplicar pelo vetor
	 */
	public void escalar(double escalar) {
		x *= escalar;
		y *= escalar;
		z *= escalar;
	}
}
