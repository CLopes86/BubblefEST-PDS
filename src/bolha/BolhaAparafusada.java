package bolha;

import java.awt.Graphics2D;
import java.awt.geom.Point2D;
import java.util.Set;

import mundo.Grelha;
import prof.jogos2D.efeito.EfeitoComDuracao;
import prof.jogos2D.image.ComponenteVisual;

/**
 * Bolha que está aparafusada ao fundo, ou seja, mesmo que esteja sozinha não
 * cai. Para desaparafusar basta atingi-la diretamente com um projétil
 */
public class BolhaAparafusada extends BolhaNormal {

	public BolhaAparafusada(ComponenteVisual imagem) {
		super(Cor.SEM_COR, imagem);
	}

	@Override
	public Set<Cor> getCores() {
		return Set.of();
	}

	@Override
	public boolean estaFixa() {
		return true;
	}

	@Override
	public void impactada(Bolha b) {
		// quando impactada, desaparafusa-se e é como se rebentasse
		rebentar();
	}

	@Override
	public boolean rebentar() {
		// quando rebenta é preciso remover da grelha
		Grelha g = getMundo().getGrelha();
		g.removerBolha(this);

		// quando rebenta gera o efeito de desaparafusar
		EfeitoRodar fx = new EfeitoRodar(getImagem(), g.posEcran(getPosicaoGrelha()), 20);
		getMundo().addFx(fx);
		return true;
	}

	/**
	 * Efeito que vai "desaparafusar a bola", rodando-a no sentido do desaparafusar
	 */
	private class EfeitoRodar extends EfeitoComDuracao {

		private ComponenteVisual imagem;
		private Point2D.Float posicao;

		public EfeitoRodar(ComponenteVisual img, Point2D.Float pos, int duracao) {
			super(duracao);
			imagem = img;
			posicao = pos;
		}

		@Override
		protected void fazerAtualizacao(int ciclo) {
			imagem.rodar(-Math.PI / 6);
		}

		@Override
		public void desenhar(Graphics2D g) {
			imagem.desenharCentrado(g, posicao);
		}
	}
}
