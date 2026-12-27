package game;

import java.awt.*;

import javax.swing.*;

import mundo.Mundo;
import mundo.fimjogo.FimJogoResult;

import java.io.*;
import java.awt.event.*;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferStrategy;
import java.awt.image.BufferedImage;
import prof.jogos2D.efeito.EfeitoImagem;
import prof.jogos2D.elemento.ElementoGraficoDefault;
import prof.jogos2D.image.*;
import prof.jogos2D.util.ImageLoader;
import prof.jogos2D.util.MouseInput;
import prof.jogos2D.util.SKeyboard;
import prof.jogos2D.util.Vector2D;
import projetil.Projetil;

import java.util.ArrayList;

/**
 * classe que representa o jogo
 */
public class ESTouraBolhas extends JFrame {
	private static final long serialVersionUID = 1L;

	// constantes que definem o tamanho da zona de jogo
	private static final int COMPRIMENTO = 500;
	private static final int ALTURA = 670;

	// constantes que definem o tamanho da bolha e da grelha de jogo
	private static final int ALTURA_GRELHA = 670;
	private static final int RAIO_BOLHA = 20;
	private static final int DIAM_BOLHA = RAIO_BOLHA * 2;
	private static final int ALTURA_LINHA = (int) Math.round(DIAM_BOLHA * 0.866);
	private static final int MIN_LINHAS = ALTURA_GRELHA / ALTURA_LINHA;
	private static final int MIN_LINHAS_LIVRES = 8;

	// constantes que definem a posição da barra de estado e locais onde escrever a
	// informação textual, bem como as fontes e cores a usar
	private static final int POSICAO_STATUS_X = 10;
	private static final int POSICAO_STATUS_Y = 610;
	private static final int POSICAO_NIVEL_X = POSICAO_STATUS_X + 10;
	private static final int POSICAO_NIVEL_Y = POSICAO_STATUS_Y + 30;
	private static final int POSICAO_TEMPO_X = POSICAO_STATUS_X + 90;
	private static final int POSICAO_TEMPO_Y = POSICAO_STATUS_Y + 20;
	private static final int POSICAO_JOGADAS_X = POSICAO_STATUS_X + 90;
	private static final int POSICAO_JOGADAS_Y = POSICAO_STATUS_Y + 45;
	private static final int POSICAO_STATUSDIR_X = POSICAO_STATUS_X + 280;
	private static final int POSICAO_BOMBAS_X = POSICAO_STATUSDIR_X + 90;
	private static final int POSICAO_BOMBAS_Y = POSICAO_STATUS_Y + 45;
	private static final int POSICAO_MISSEIS_X = POSICAO_STATUSDIR_X + 35;
	private static final int POSICAO_MISSEIS_Y = POSICAO_STATUS_Y + 45;
	private static final int POSICAO_PROXIMA_X = POSICAO_STATUSDIR_X + 160;
	private static final int POSICAO_PROXIMA_Y = POSICAO_STATUS_Y + 25;
	private static final int SOMBRA = 2;
	private static final Color statusCor = new Color(220, 220, 50);
	private static final Color statusCorSombra = new Color(90, 90, 90);
	private static final Font statusFont = new Font("Monospaced", Font.BOLD, 22);
	private static final GradientPaint FUNDO_PAINT = new GradientPaint(0, 0, new Color(60, 60, 252), 0, ALTURA,
			new Color(20, 20, 80));

	// variáveis para os vários elementos gráficos
	private Canvas zonaJogo = null; // onde o jogo vai ser desenhado
	private BufferedImage imagemJogo; // imagem para o fundo do jogo
	private final Object bufferLock = new Object(); // para evitar escritas ao mesmo tempo na imagem
	private BufferStrategy buffer;
	private Graphics ecran;

	private Image statusImg; // a imagem da barra de estado
	private Image statusDirImg; // a imagem da barra de estado da direita
	private EfeitoImagem msgVitoria; // a mensagem a mostrar em caso de vitória
	private EfeitoImagem msgPerdeu; // a mensagem a mostrar em caso de derrota

	// variáveis transversais aos vários níveis
	private int numNiveis = 11; // quantos níveis existem (pode vir a ser lido de um ficheiro, por isso não é
								// uma constante)

	// variáveis para a gestão do nível atual
	private int nivel; // número do nivel atual
	private Mundo mundo = null; // o mundo deste nível
	private FabricaBolhasProjeteis fabrica; // a fabrica de elmentos neste nível
	private boolean nivelTerminado = true; // se está o nível está a decorrer ou não
	private boolean ganhouNivel; // se completou o nível, ou ainda está a jogar

	private Thread atualizadora; // thread que vai actualizar o jogo de x em x milisegundos
	private MouseInput mouseInput; // controlo do rato
	private SKeyboard keyInput; // controlo do teclado

	// variáveis para o lançador de projéteis
	private Point posicaoLancador;
	private Projetil atualProjetil, proximoProjetil;
	private Point lastPosicao = new Point(0, 0); // onde foi a última posição do rato ao apontar o lançador

	/**
	 * Inicializa o jogo e começa no nível 1
	 */
	public void play() {
		prepararCanvasJogo();
		criarImagemJogo();
		// TODO Não é um TODO a sério, mas alerta para que se se quiser testar um nível
		// específico, deve-se fazer setNivel( nivelEspecifico ), em vez de começar no 1
		setNivel(1);
		// no fim está tudo pronto para mandar desenhar o mundo
		zonaJogo.repaint();
	}

	/**
	 * define qual o nível que se vai jogar
	 * 
	 * @param n número do nível a jogar
	 */
	private void setNivel(int n) {
		nivel = n;
		lerNivel("data/niveis/nivel_" + nivel + ".nvl");
		comecarNivel();
	}

	/**
	 * ler a informação do nivel no ficheiro indicado
	 * 
	 * @param file ficheiro com a informação do nível
	 */
	private void lerNivel(String file) {
		NivelReader reader = new NivelReader();
		try {
			mundo = reader.lerNivel(RAIO_BOLHA, MIN_LINHAS, MIN_LINHAS_LIVRES, file);
		} catch (IOException e) {
			// o ficheiro não existe ou não se consegue ler
			erroFatal("Não foi possível ler o ficheiro do nível: " + file);
		} catch (NivelInvalidoException e) {
			// o ficheiro existe, mas está mal escrito (a mensagem diz o quê)
			erroFatal(e.getMessage());
		}
	}

	/**
	 * Mostra uma mensagem de erro ao jogador e termina o jogo,
	 * porque sem um nível válido não é possível continuar.
	 * 
	 * @param msg a mensagem de erro
	 */
	private void erroFatal(String msg) {
		JOptionPane.showMessageDialog(this, msg, "Erro no nível", JOptionPane.ERROR_MESSAGE);
		System.exit(1);   // 1 = o programa terminou por causa de um erro
	}

	/** Começa a jogar o nível */
	private void comecarNivel() {
		nivelTerminado = false;
		msgVitoria.reset();
		msgPerdeu.reset();
		ganhouNivel = false;
		desenharMundoCanvas(); // desenha uma primeira versão do nível
		JOptionPane.showMessageDialog(this, mundo.mensagemInicio());

		// criar os primeiros projéteis para o lançador
		posicaoLancador = new Point(mundo.getGrelha().largura() / 2, 600);
		fabrica = mundo.getFabrica();
		atualProjetil = fabrica.criaProjetilBolha(posicaoLancador);
		mundo.getLancador().setProjetil(atualProjetil);
		proximoProjetil = fabrica.criaProjetilBolha(posicaoLancador);

		// tudo pronto para começar o nível
		mundo.comecar();
		atualizadora = new Actualizador();
		atualizadora.start();
	}

	/**
	 * Em cada ciclo é necessário atualizar o input, quer do rato quer do teclado
	 */
	public void atualizarInput() {
		// apontar usando o rato
		Point agora = mouseInput.getPosicaoAtual();
		if (!lastPosicao.equals(agora)) {
			apontar(agora);
			lastPosicao = agora;
		}
		// ver as ações especiais como disparar e trocar de projétil com o rato
		if (mouseInput.botaoEstaPremido(1)) {
			disparar();
			mouseInput.limpaBotao(1);
		} else if ((mouseInput.botaoEstaPremido(3) || keyInput.estaPremida(KeyEvent.VK_C)) /* && !trocando */) {
			trocar();
			mouseInput.limpaBotao(3);
			keyInput.limpaTecla(KeyEvent.VK_C);
		}
		// apontar usando o teclado
		if (keyInput.estaPremida(KeyEvent.VK_LEFT))
			mundo.getLancador().rodar(-0.02);
		else if (keyInput.estaPremida(KeyEvent.VK_RIGHT))
			mundo.getLancador().rodar(0.02);

		// ver as ações especiais como disparar e desistir do nivel
		if (keyInput.estaPremida(KeyEvent.VK_SPACE))
			disparar();
		else if (keyInput.estaPremida(KeyEvent.VK_R)) {
			// R = desistir e reiniciar o nível (pedido no enunciado)
			desistir();
			keyInput.limpaTecla(KeyEvent.VK_R);   // para não ser lida outra vez no ciclo seguinte
		}
		// ver as ações de ativar uma bomba ou o míssil
		else if (keyInput.estaPremida(KeyEvent.VK_M)) {
			mudarParaEspecial("misseis");
			keyInput.limpaTecla(KeyEvent.VK_M);
		} else if (keyInput.estaPremida(KeyEvent.VK_B)) {
			mudarParaEspecial("bombas");
			keyInput.limpaTecla(KeyEvent.VK_B);
		} else if (keyInput.estaPremida(KeyEvent.VK_E)) {      // ← NOVO
			// E = Eliminador de cor (o projétil livre)
			mudarParaEspecial("livres");
			keyInput.limpaTecla(KeyEvent.VK_E);
		}
	}

	/** aponta o lançador para posição no écran */
	private void apontar(Point mpos) {
		Vector2D dir = new Vector2D(mpos.x - posicaoLancador.x, mpos.y - posicaoLancador.y);
		mundo.getLancador().setDirecao(dir);
	}

	/** dispara o lançador de projéteis */
	private void disparar() {
		// não pode disparar enquanto o projétil anterior ainda está em jogo
		if (mundo.temProjetil())
			return;
		mundo.getLancador().disparar();
		atualProjetil = proximoProjetil;
		mundo.getLancador().setProjetil(atualProjetil);
		proximoProjetil = fabrica.criaProjetilBolha(posicaoLancador);
	}

	/**
	 * Carrega no lançador um projétil especial (míssil, bomba, ...), se ainda houver.
	 * Substitui o mudarParaMissil() e o mudarParaBomba(), que eram iguais.
	 *
	 * @param tipo o tipo de projétil especial (ex.: "misseis", "bombas")
	 */
	private void mudarParaEspecial(String tipo) {
		mundo.ativarEspecial(tipo);
	}

	/** troca o projetil atual com o próximo */
	private void trocar() {
		Projetil t = atualProjetil;
		atualProjetil = proximoProjetil;
		proximoProjetil = t;
		mundo.getLancador().setProjetil(atualProjetil);
	}

	/** desiste do nível atual */
	private void desistir() {
		nivelTerminado = true;
		ganhouNivel = false;
	}

	/** Desenha as barras de estado no jogo */
	private void desenharStatus(Graphics2D g) {
		// desenha a informação de status do nível
		g.drawImage(statusImg, POSICAO_STATUS_X, POSICAO_STATUS_Y, null);
		g.drawImage(statusDirImg, POSICAO_STATUSDIR_X, POSICAO_STATUS_Y, null);
		String nivelStr = "" + nivel;
		String tempoStr = "" + tempoJogoString(mundo.tempoJogo());
		String jogadasStr = "" + mundo.numJogadasFeitas();
		String bombasStr = "" + mundo.numeroEspeciais("bombas");
		String misseisStr = "" + mundo.numeroEspeciais("misseis");

		g.setFont(statusFont);
		g.setColor(statusCorSombra);
		g.drawString(nivelStr, POSICAO_NIVEL_X + SOMBRA, POSICAO_NIVEL_Y + SOMBRA);
		g.drawString(tempoStr, POSICAO_TEMPO_X + SOMBRA, POSICAO_TEMPO_Y + SOMBRA);
		g.drawString(jogadasStr, POSICAO_JOGADAS_X + SOMBRA, POSICAO_JOGADAS_Y + SOMBRA);
		g.drawString(bombasStr, POSICAO_BOMBAS_X + SOMBRA, POSICAO_BOMBAS_Y + SOMBRA);
		g.drawString(misseisStr, POSICAO_MISSEIS_X + SOMBRA, POSICAO_MISSEIS_Y + SOMBRA);

		g.setColor(statusCor);
		g.drawString(nivelStr, POSICAO_NIVEL_X, POSICAO_NIVEL_Y);
		g.drawString(tempoStr, POSICAO_TEMPO_X, POSICAO_TEMPO_Y);
		g.drawString(jogadasStr, POSICAO_JOGADAS_X, POSICAO_JOGADAS_Y);
		g.drawString(bombasStr, POSICAO_BOMBAS_X, POSICAO_BOMBAS_Y);
		g.drawString(misseisStr, POSICAO_MISSEIS_X, POSICAO_MISSEIS_Y);

		g.setFont(new Font("SansSerif", Font.BOLD, 15));
		g.setColor(new Color(230, 235, 255));
		// g.drawString("Pontos: " + , 12, ALTURA - 38);
		g.setFont(new Font("SansSerif", Font.PLAIN, 12));
		g.setColor(new Color(170, 178, 210));
		g.drawString(
				"Rato/setas: apontar  |  Clique/Espaço: disparar  |  Botão dto/C: trocar  |  R: reiniciar",
				12, ALTURA - 5);

		// próxima bola
		AffineTransform old = g.getTransform();
		g.translate(POSICAO_PROXIMA_X, POSICAO_PROXIMA_Y);
		g.scale(0.8, 0.8);
		if (proximoProjetil != null)
			proximoProjetil.desenhar(g, 0, 0);
		g.setTransform(old);
	}

	/**
	 * Desenha o mundo na imagem de jogo, não é o que desenha o jogo na janela. Este
	 * método é chamado após o atualizar() para garantir que o mundo é desenhado
	 * com as últimas alterações
	 */
	private void desenharMundoCanvas() {
		do {
			do {
				Graphics2D g = imagemJogo.createGraphics();
				g.setPaint(FUNDO_PAINT);
				g.fillRect(0, 0, COMPRIMENTO, ALTURA);

				synchronized (bufferLock) {
					if (mundo != null)
						mundo.draw(g);
				}
				try {
					desenharStatus(g);
					ecran = buffer.getDrawGraphics();
					ecran.drawImage(imagemJogo, 0, 0, null);
				} finally {
					g.dispose();
					ecran.dispose();
				}
			} while (buffer.contentsRestored());
			buffer.show();
		} while (buffer.contentsLost());
		Toolkit.getDefaultToolkit().sync();
	}

	/**
	 * Desenha a zona de jogo
	 * 
	 * @param g onde desenhar
	 */
	private synchronized void drawGameArea(Graphics2D g) {
		// desenha o mundo
		synchronized (bufferLock) {
			if (imagemJogo != null) {
				g.drawImage(imagemJogo, 0, 0, null);
			}
		}
	}

	/**
	 * Retorna o tempo de jogo já formatado numa string
	 * 
	 * @param tempo tempo a formatar
	 * @return o tempo de jogo já formatado numa string
	 */
	private String tempoJogoString(long tempo) {
		long duracao = tempo;
		long minutos = duracao / 60000;
		long segundos = (duracao % 60000) / 1000;
		long decimos = tempo % 10;
		return String.format("%d:%02d.%1d", minutos, segundos, decimos);
	}

	/** indica se ainda há mais níveis para jogar */
	private boolean temProximoNivel() {
		return nivel < numNiveis;
	}

	/**
	 * Verifica se o lançador está carregado com projéteis válidos, pois com bolhas
	 * a rebentar/cair pode já não haver mais bolhas da cor no jogo
	 */
	private void verificarValidadeProjeteis() {
		if (!atualProjetil.eValido()) {
			atualProjetil = fabrica.criaProjetilBolha(posicaoLancador);
			mundo.getLancador().setProjetil(atualProjetil);
		}

		if (!proximoProjetil.eValido())
			proximoProjetil = fabrica.criaProjetilBolha(posicaoLancador);
	}

	/** método chamado quando se termina um nível */
	private void terminouNivel() {
		if (ganhouNivel) {
			String[] opcoes = { "Repetir", "Seguinte" };
			String msg = "<html>Completaste este nível com sucesso!<br>Demoraste " + tempoJogoString(mundo.tempoJogo())
					+ " <br>" + "Fizeste " + mundo.numJogadasFeitas() + " jogadas<br>";
			int res = JOptionPane.showOptionDialog(this, msg, "Vitória!!",
					JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null, opcoes, opcoes[0]);
			if (res == 1)
				proximoNivel();
			else
				setNivel(nivel);
		} else {
			String[] opcoes = { "Repetir", "Recomeçar" };
			String msg = "<html>Não conseguiste completar este nível!<br>Mas podes sempre repetir, ou até começar de novo!";
			int res = JOptionPane.showOptionDialog(this, msg, "Vitória!!",
					JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null, opcoes, opcoes[0]);
			if (res == 1)
				setNivel(1);
			else
				setNivel(nivel);
		}
	}

	/** passa para o próximo nível */
	private void proximoNivel() {
		if (temProximoNivel())
			setNivel(nivel + 1);
	}

	/**
	 * Classe responsável pela criação da thread que vai atualizar o mundo de x em
	 * x segundos
	 */
	class Actualizador extends Thread {
		// tempo entre frames é de 33 milisegundos o que dá umas 30 frames por segundo
		private static final int TEMPO_ENTRE_FRAMES = 33;
		ArrayList<Long> tempos = new ArrayList<>();

		public void run() {
			boolean finished = false;
			long ultimoTempo = System.currentTimeMillis();
			long tempoAtual;
			while (!nivelTerminado) {
				ultimoTempo = System.currentTimeMillis();
				if (!finished) {
					atualizarInput();
					verificarValidadeProjeteis();
				}
				mundo.atualizar();
				// vai atualizar todos os elementos do jogo
				if (!finished) {
					FimJogoResult fj = mundo.acabou();
					if (fj == FimJogoResult.VITORIA) {
						finished = true;
						ganhouNivel = true;
						mundo.addFx(msgVitoria);
						// tempoFimJogo = System.currentTimeMillis();
					} else if (fj == FimJogoResult.DERROTA) {
						finished = true;
						mundo.addFx(msgPerdeu);
					}
				}
				if (finished && mundo.isOver()) {
					nivelTerminado = true;
				}
				// desenharMundo();
				desenharMundoCanvas();

				try {
					tempoAtual = System.currentTimeMillis();
					long dif = tempoAtual - ultimoTempo;
					// ultimoTempo = tempoAtual;
					tempos.add(dif);
					if (TEMPO_ENTRE_FRAMES - dif > 0)
						sleep(TEMPO_ENTRE_FRAMES - dif);
				} catch (InterruptedException e) {
				}
			}
			terminouNivel();
		}
	};

	/** prepara as mensagens do final do nível e da barra de status */
	private void setupImagens() {
		ComponenteAnimado vit = new ComponenteAnimado(
				(BufferedImage) ImageLoader.getLoader().getImage("data/mensagens/vitoria.png"), 3, 3);
		int px = (zonaJogo.getWidth() - vit.getComprimento()) / 2;
		int py = (zonaJogo.getHeight() - vit.getAltura()) / 2;
		msgVitoria = new EfeitoImagem(new ElementoGraficoDefault(new Point(px, py), vit), 60);

		ComponenteAnimado go = new ComponenteAnimado(
				(BufferedImage) ImageLoader.getLoader().getImage("data/mensagens/perdeu.png"), 3, 3);
		px = (getZonaJogo().getWidth() - go.getComprimento()) / 2;
		py = (getZonaJogo().getHeight() - go.getAltura()) / 2;
		msgPerdeu = new EfeitoImagem(new ElementoGraficoDefault(new Point(px, py), go), 60);

		statusImg = ImageLoader.getLoader().getImage("data/fundos/status.png");
		statusDirImg = ImageLoader.getLoader().getImage("data/fundos/status_dir.png");
	}

	private Canvas getCanvasJogo() {
		Canvas drawArea = zonaJogo;
		if (drawArea == null) {
			drawArea = new Canvas();
			drawArea.setIgnoreRepaint(true);
			drawArea.setSize(COMPRIMENTO, ALTURA);
			drawArea.setBackground(Color.pink);
			drawArea.setPreferredSize(new Dimension(COMPRIMENTO, ALTURA));

		}
		zonaJogo = drawArea;
		return drawArea;
	}

	private void prepararCanvasJogo() {
		zonaJogo.createBufferStrategy(2);
		buffer = zonaJogo.getBufferStrategy();
		mouseInput = new MouseInput(zonaJogo);
		keyInput = new SKeyboard();
	}

	/**
	 * Constroi o jogo
	 */
	public ESTouraBolhas() {
		super();
		setupInterface();
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setLocationRelativeTo(null);
	}

	/** Prepara a interface gráfica */
	private void setupInterface() {
		this.setTitle("Bubble fEST");
		this.setContentPane(getJContentPane());
		this.pack();
		this.setResizable(false);
		setIgnoreRepaint(true);
		setupImagens();
	}

	/**
	 * This method initializes jContentPane
	 * 
	 * @return javax.swing.JPanel
	 */
	private JPanel getJContentPane() {
		JPanel jContentPane = null;
		if (jContentPane == null) {
			jContentPane = new JPanel();
			jContentPane.setLayout(new BorderLayout());
			// jContentPane.add(getZonaJogo(), BorderLayout.CENTER);
			jContentPane.add(getCanvasJogo(), BorderLayout.CENTER);
		}
		return jContentPane;
	}

	/**
	 * Inicializa a zonaJogo, definindo a gestão do rato e dos desenhos do mundo
	 */
	private JPanel getZonaJogo() {
		JPanel zonaJogo = null;
		if (zonaJogo == null) {
			zonaJogo = new JPanel() {
				public void paint(Graphics g) {
					Graphics2D g2d = (Graphics2D) g;
					g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
							RenderingHints.VALUE_INTERPOLATION_BILINEAR);
					g2d.setRenderingHint(RenderingHints.KEY_RENDERING,
							RenderingHints.VALUE_RENDER_QUALITY);
					g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
							RenderingHints.VALUE_ANTIALIAS_ON);
					drawGameArea((Graphics2D) g);
				}
			};
			zonaJogo.setLayout(new GridBagLayout());
			zonaJogo.setPreferredSize(new Dimension(COMPRIMENTO, ALTURA));
			zonaJogo.setSize(COMPRIMENTO, ALTURA);
			zonaJogo.setBackground(Color.pink);
			mouseInput = new MouseInput(zonaJogo);
		}
		return zonaJogo;
	}

	/** Cria a imagem que vai ser usada para desenhar o mundo em background */
	private void criarImagemJogo() {
		int w = Math.max(1, getWidth());
		int h = Math.max(1, getHeight());
		synchronized (bufferLock) {
			imagemJogo = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
		}
	}

	/**
	 * Arranca com o jogo
	 * 
	 * @param args
	 */
	public static void main(String[] args) {
		ESTouraBolhas bloons = new ESTouraBolhas();
		bloons.setVisible(true);
		bloons.play();
	}
}
