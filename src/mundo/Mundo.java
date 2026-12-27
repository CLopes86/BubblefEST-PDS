package mundo;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.geom.AffineTransform;
import java.util.ArrayList;
import java.util.List;
import java.util.Map; // a "tabela" chave → valor
import java.util.HashMap; // a implementação de Map que vamos usar
import java.util.Objects;

import bolha.Bolha;
import game.FabricaBolhasProjeteis;
import mundo.fimjogo.FimJogo;
import mundo.fimjogo.FimJogoResult;
import prof.jogos2D.efeito.Efeito;
import prof.jogos2D.util.Vector2D;
import projetil.Projetil;
import bolha.ObservadorTriplo;

/**
 * classe que agrupa todos os elementos que se movem no jogo
 */
public class Mundo implements ObservadorTriplo{

	// constante com a cor de desenho da grelha
	private static final Color COR_GRELHA = new Color(200, 100, 100);

	// listas com os vários elementos do jogo
	private List<Efeito> fxs = new ArrayList<>(); // efeitos visuais como explosões, etc
	private List<Efeito> fxsNovos = new ArrayList<>(); // efeitos visuais a serem adicionados num ciclo

	// os elementos chave: grelha, fábrica, lançador, projétil e fim jogo
	private Grelha grelha;
	private FabricaBolhasProjeteis fabrica;
	private Lancador lancador;
	private Projetil projetil;
	private FimJogo fimJogo;

	// variáveis de controlo do nível
	private int minLinhasLivres;
	private int numJogadas = 0;
	private long inicioJogo;
	private String msgInicio;
	private Map<String, Integer> especiais = new HashMap<>();

	/**
	 * Cria o mundo, indicando a largura e altura dos produtos
	 * 
	 * @param largura largura dos produtos
	 * @param altura  altura dos produtos
	 */
	public Mundo(int raio, int numLinhas, int minLinhasLivres, int numColunas) {
		grelha = new Grelha(numLinhas, numColunas, raio);
		fabrica = new FabricaBolhasProjeteis(this);
		lancador = new Lancador(this, new Vector2D(0, -1));
		reposicionarLancador();
		this.minLinhasLivres = minLinhasLivres;
	}

	/**
	 * reposiciona o lançador, para os casos em que a grelha tenha sido
	 * redimensionada
	 */
	private void reposicionarLancador() {
		Point pl = new Point(grelha.largura() / 2, grelha.altura() - 50);
		lancador.setPosicao(pl);
	}

	/**
	 * atualiza o mundo, isto é, efetua um ciclo de processamento
	 */
	public void atualizar() {
		// adicionar os efeitos que foram criados no último ciclo, pois só neste devem
		// ser considerados
		fxsNovos.forEach(f -> fxs.add(f));
		fxsNovos.clear();

		if (projetil != null) { // mover o projetil se existir
			if (!projetil.mover()) // se moveu continua senão é porque atingiu um alvo
				projetil = null;
		}

		grelha.removerSoltas();

		// esperar que não hajam efeitos especiais para ajustar a altura da grelha
		if (fxs.size() == 0) {
			// subir ou descer a grelha segundo o espaço livre
			if (grelha.espacoLivreFundo() < minLinhasLivres) {
				grelha.addLinha();
				reposicionarLancador();
			}
			if (grelha.espacoLivreFundo() > minLinhasLivres && grelha.numLinhas() > 19) {
				grelha.removeLinha();
				reposicionarLancador();
			}
		}

		// atualizar os efeitos
		fxs.forEach(e -> e.atualizar());
		fxs.removeIf(e -> e.terminou());
	}

	/**
	 * desenha o mundo e os seus constituintes
	 * 
	 * @param g o ambiente gráfico onde se vai desenhar
	 */
	public void draw(Graphics2D g) {
		// desenhar a grelha
		AffineTransform oldT = g.getTransform();
		if (grelha.altura() > 670) {
			g.translate(0, 670 - grelha.altura());
		}
		grelha.getBolhas().forEach(b -> b.desenhar(g));

		// desenhar limites da grelha
		g.setColor(COR_GRELHA);
		g.drawRect(0, 0, grelha.largura(), grelha.altura());
		g.drawRect(2, 2, grelha.largura() - 4, grelha.altura() - 4);

		lancador.desenhar(g);
		if (projetil != null)
			projetil.desenhar(g);

		fxs.forEach(fx -> fx.desenhar(g));

		g.setTransform(oldT);

		// depois de tudo desenhado remover os efeitos visuais "fora de prazo"
		fxs.removeIf(fx -> fx.terminou());
	}

	/** retorna a fábrica de elementos deste mundo */
	public FabricaBolhasProjeteis getFabrica() {
		return fabrica;
	}

	/** retorna a grelha deste mundo */
	public Grelha getGrelha() {
		return grelha;
	}

	/** define os modos de fim de jogo */
	public void setFimJogo(FimJogo fimJogo) {
		this.fimJogo = fimJogo;
	}

	/** define qual a mensagem a aparecer quando o mundo inicía */
	public void setMensagemInicio(String msgInicio) {
		this.msgInicio = msgInicio;
	}

	/** retorna o lançador deste mundo */
	public Lancador getLancador() {
		return lancador;
	}

	/**
	 * Adiciona um efeito especial ao mundo
	 * 
	 * @param fx o efeito a adicionar
	 */
	public void addFx(Efeito fx) {
		fxsNovos.add(Objects.requireNonNull(fx));
	}

	/**
	 * Remove um efeito especial do mundo
	 * 
	 * @param fx o efeito a remover
	 */
	public void removeFx(Efeito fx) {
		fxs.remove(fx);
	}

	/**
	 * indica se o nível já acabou. O nível acaba se não houver efeitos em execução
	 */
	public boolean isOver() {
		return fxs.isEmpty() && fxsNovos.isEmpty();
	}

	/**
	 * Retorna o número de efeitos que tem
	 * 
	 * @return o número de efeitos que tem
	 */
	public int getFxsCount() {
		return fxs.size();
	}

	/**
	 * Adiciona uma bola ao mundo
	 * 
	 * @param lin linha onde colocar
	 * @param col coluna onde colocar
	 * @param b   a bola a colocar
	 */
	public void addBolha(int lin, int col, Bolha b) {
		Point pos = new Point(col, lin);
		b.setPosicao(this, pos);
		grelha.colocarBolha(new Point(col, lin), b);
	}

	/** define a grelha a usar neste mundo */
	public void setGrelha(Grelha g) {
		this.grelha = g;
	}

	/** coloca um projétil no mundo */
	public void addProjetil(Projetil p) {
		projetil = p;
		numJogadas++;
	}

	/** indica se o mundo tem algum projétil em movimento */
	public boolean temProjetil() {
		return projetil != null;
	}

	/**
	 * Retorna o estado do mundo. O estado pode ser de vitória, derrota ou continuar
	 * o jogo
	 * 
	 * @return o estado do mundo.
	 */
	public FimJogoResult acabou() {
		return fimJogo.acabou(this);
	}

	/**
	 * indica se o mundo está vazio, isto é, não tem bolas (as sem cor não contam)
	 */
	public boolean estaVazio() {
		return grelha.estaVazia();
	}

	/** retorna quantas jogadas já foram feitas */
	public int numJogadasFeitas() {
		return numJogadas;
	}

	/** retorna o tempo de jogo neste nível */
	public long tempoJogo() {
		return System.currentTimeMillis() - inicioJogo;
	}

	/** começa o nível */
	public void comecar() {
		inicioJogo = System.currentTimeMillis();
	}

	/** retorna a mensagem de começo de nível */
	public String mensagemInicio() {
		return msgInicio;
	}

	/**
	 * Define quantos projéteis especiais de um dado tipo há neste nível. Substitui
	 * o setNumeroMisseis() e o setNumeroBombas().
	 *
	 * @param tipo   o tipo de projétil (ex.: "bombas", "misseis","livres")
	 * @param numero quantos há
	 */
	public void setNumeroEspeciais(String tipo, int numero) {
		especiais.put(tipo, numero);
	}

	/**
	 * Indica quantos projéteis especiais de um tipo ainda há. Substitui o
	 * numeroBombas() e o numeroMisseis().
	 *
	 * @param tipo o tipo de projétil
	 * @return quantos há (0 se o nível não tiver nenhum desse tipo)
	 */
	public int numeroEspeciais(String tipo) {
		return especiais.getOrDefault(tipo, 0);
	}

	/**
	 * Ativa um projétil especial (se ainda houver): gasta um e carrega-o no
	 * lançador. Substitui o ativarMissil() e o ativarBomba(), que eram iguais.
	 *
	 * @param tipo o tipo de projétil a ativar (ex.: "bombas")
	 * @return true se foi ativado, false se já não havia
	 */
	public boolean ativarEspecial(String tipo) {
		int n = numeroEspeciais(tipo);
		if (n <= 0)
			return false;
		especiais.put(tipo, n - 1);

		lancador.setProjetil(fabrica.criarProjetilEspecial(tipo, lancador.getPosicao()));
		return true;

	}

	@Override
	public void triploAtivado() {
		lancador.ativarTriplo();
		
	}

}
