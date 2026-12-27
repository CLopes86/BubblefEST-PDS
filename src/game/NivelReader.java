package game;

import java.awt.Point;
import java.io.*;

import bolha.Bolha;
import bolha.Cor;
import mundo.*;
import mundo.fimjogo.*;

/**
 * Classe usada para ler um ficheiro com a informação de um nível
 */
public class NivelReader {

	private FabricaBolhasProjeteis fabrica;

	/**
	 * 
	 * @param raio            raio das bolhas a usar neste nível
	 * @param minLinhas       quantas linhas tem de ter no mínimo toda a grelha
	 * @param minLinhasLivres quantas linhas têm de estar livres entre o lançador e
	 *                        a primeira linha ocupada
	 * @param file            ficheiro a ler
	 * @return o mundo associado ao nível
	 * @throws IOException            quando não é possível ler o ficheiro
	 * @throws NivelInvalidoException quando o ficheiro tem um erro de formato
	 */
	public Mundo lerNivel(int raio, int minLinhas, int minLinhasLivres, String file)
			throws IOException, NivelInvalidoException {   // ← ALTERADO
		try (BufferedReader in = new BufferedReader(new FileReader(file))) {
			// lê a info sobre a largura (número de colunas) que tem e quantas linhas estão
			// preenchidas
			String dimensoes[] = in.readLine().split(",");
			int numColunas = Integer.parseInt(dimensoes[0]);
			int linhasPreenchidas = Integer.parseInt(dimensoes[1]);
			int numLinhasGrelha = Math.max(minLinhas, linhasPreenchidas);

			// cria o mundo
			Mundo m = new Mundo(raio, numLinhasGrelha, minLinhasLivres, numColunas);
			fabrica = m.getFabrica();

			// ler a informação das bolhas nas linhas e colunas
			for (int linha = 0; linha < linhasPreenchidas; linha++) {
				String[] infoBolas = in.readLine().split(",");
				for (int c = 0; c < numColunas; c++) {
					Bolha b = lerBolha(infoBolas[c]);
					if (b != null)   // null = célula vazia
						m.addBolha(linha, c, b);
				}
			}

			// ler os modos de fim de jogo
			FimJogo fj = lerFimJogo(in);
			m.setFimJogo(fj);
			String msgEntrada = in.readLine();
			m.setMensagemInicio(msgEntrada);

			// ler a informação dos projéteis especiais (misseis, bombas, livres...)
			// cada linha tem o formato "tipo,quantidade"
			String linha = in.readLine();
			while (linha != null) {
				if (!linha.isBlank()) {
					String info[] = linha.split(",");
					String tipo = info[0].trim();
					int numero = Integer.parseInt(info[1].trim());
					m.setNumeroEspeciais(tipo, numero);
				}
				linha = in.readLine();
			}

			return m;
		} catch (RuntimeException e) {   // ← ALTERADO (era catch (Exception e))
			// qualquer erro ao interpretar o ficheiro (número inválido, valor em falta,
			// bolha ou objetivo desconhecido...) quer dizer que o nível está mal escrito.
			// Encadeia a exceção: guarda a original como causa.
			// (a IOException não é apanhada aqui: sobe tal como está)
			throw new NivelInvalidoException("O nível " + file + " tem um erro: " + e.getMessage(), e);
		}
	}

	/**
	 * Lê os objetivos de fim de jogo (vitória e derrota).
	 * Cada linha pode ter VÁRIOS objetivos separados por ";",
	 * ex.: "JOGADAS,15;TEMPO,60".
	 *
	 * Usa o padrão Composite:
	 * - todos os objetivos de vitória vão para um ObjetivoTodos (têm de ser TODOS cumpridos);
	 * - todos os objetivos de derrota vão para um ObjetivoAlgum (basta UM para perder).
	 *
	 * @param in ficheiro de onde ler as infos
	 * @return o fim de jogo com os objetivos do nível
	 * @throws IOException se alguma coisa correr mal na leitura
	 */
	private FimJogo lerFimJogo(BufferedReader in) throws IOException {
		String[] objetivosVitoria = in.readLine().split(";");
		ObjetivoTodos vitoria = new ObjetivoTodos();
		for (String objetivo : objetivosVitoria) {
			String[] info = objetivo.split(",");
			vitoria.add(lerObjetivoVitoria(info));
		}

		String[] objetivosDerrota = in.readLine().split(";");
		ObjetivoAlgum derrota = new ObjetivoAlgum();
		for (String objetivo : objetivosDerrota) {
			String[] info = objetivo.split(",");
			derrota.add(lerObjetivoDerrota(info));
		}

		return new FimJogo(vitoria, derrota);
	}

	/**
	 * Cria UM objetivo de vitória a partir da sua informação no ficheiro.
	 * Ex.: "COR,5" chega aqui como ["COR", "5"].
	 *
	 * @param info o objetivo já partido pelas vírgulas
	 * @return o objetivo de vitória correspondente
	 */
	private Objetivo lerObjetivoVitoria(String[] info) {
		return switch (info[0].trim()) {
			case "TODAS" -> new VitoriaTodas();
			case "COR" -> new ObjetivoCorEliminada(lerCor(info[1]));
			case "SOCOR" -> new VitoriaSoCor(lerCor(info[1]));
			case "BOLHA" -> {
				Point p = lerPosicao(info);
				fabrica.marcarBolhaComoAlvo(p.y, p.x);
				yield new ObjetivoBolhaEliminada(p);
			}
			case "DEIXABOLHA" -> new VitoriaDeixaBolha(lerPosicao(info));
			// qualquer outra palavra é um erro no ficheiro do nível
			default -> throw new IllegalArgumentException("objetivo de vitória desconhecido: " + info[0]);
		};
	}

	/**
	 * Cria UM objetivo de derrota a partir da sua informação no ficheiro.
	 * Ex.: "JOGADAS,15" chega aqui como ["JOGADAS", "15"].
	 *
	 * @param info o objetivo já partido pelas vírgulas
	 * @return o objetivo de derrota correspondente
	 */
	private Objetivo lerObjetivoDerrota(String[] info) {
		return switch (info[0].trim()) {
			// Sem limites: nunca perde
			case "LIVRE" -> new DerrotaLivre();

			// Limite de jogadas: info[1] é o número máximo
			case "JOGADAS" -> new DerrotaJogadas(Integer.parseInt(info[1].trim()));

			// Limite de tempo: info[1] são os SEGUNDOS.
			// ATENÇÃO: não multiplicar por 1000 aqui! A DerrotaTempo já converte.
			case "TEMPO" -> new DerrotaTempo(Integer.parseInt(info[1].trim()));

			// Perde se a cor desaparecer: REUTILIZA a mesma classe do "COR" da vitória
			case "SOCOR" -> new ObjetivoCorEliminada(lerCor(info[1]));

			// Perde se a bolha protegida desaparecer:
			// REUTILIZA a mesma classe do "BOLHA" da vitória
			case "DEIXABOLHA" -> new ObjetivoBolhaEliminada(lerPosicao(info));

			// Qualquer outra palavra é um erro no ficheiro do nível
			default -> throw new IllegalArgumentException("objetivo de derrota desconhecido: " + info[0]);
		};
	}

	/**
	 * Cria uma bolha a partir da sua informação no ficheiro.
	 * A primeira letra diz o tipo; o resto é a informação desse tipo.
	 * F, B e T embrulham outra bolha (DECORATOR), por isso chamam este
	 * método outra vez para o resto (recursividade). Ex.: "F2BC5".
	 *
	 * @param infoBola a informação da bolha (ex.: "C3", "D25", "F2BC5", " ")
	 * @return a bolha criada, ou null se a célula estiver vazia
	 */
	private Bolha lerBolha(String infoBola) {
		char tipo = infoBola.charAt(0); // só o tipo da bola
		String info = infoBola.substring(1); // resto da informação
		Bolha b = switch (tipo) {
			case ' ' -> null;   // ← NOVO: espaço = célula vazia (sem bolha)
			case 'C' -> lerBolaNormal(info);
			case 'D' -> lerBola2Cores(info);
			case 'F' -> lerFechada(info);
			case 'S' -> lerSorteio(info);
			case 'A' -> lerAparafusada(info);
			case 'R' -> lerRocha(info);
			case 'B' -> lerBomba(info);
			case 'T' -> lerBolhaTriplo(info);
			// ← ALTERADO: era "default -> null"; agora uma letra errada é um erro
			default -> throw new IllegalArgumentException("tipo de bolha desconhecido: " + infoBola);
		};
		return b;
	}

	private Bolha lerBolaNormal(String info) {
		int cor = info.charAt(0) - '1';
		return fabrica.criarBolhaNormal(Cor.values()[cor]);
	}

	private Bolha lerBola2Cores(String info) {
		int cor1 = info.charAt(0) - '1';
		int cor2 = info.charAt(1) - '1';
		return fabrica.criarBolha2Cores(Cor.values()[cor1], Cor.values()[cor2]);
	}

	private Bolha lerSorteio(String info) {
		int cor = info.charAt(0) - '1';
		return fabrica.criarBolhaSorteio(Cor.values()[cor]);
	}

	private Bolha lerFechada(String info) {
		String infoResto = info.substring(1);
		int numEscudos = Integer.parseInt(info.substring(0, 1));
		return fabrica.criarBolhaFechada(lerBolha(infoResto), numEscudos);
	}

	private Bolha lerBomba(String info) {
		return fabrica.criarBolhaBomba(lerBolha(info));
	}

	private Bolha lerAparafusada(String info) {
		return fabrica.criarBolhaAparafusada();
	}

	private Bolha lerRocha(String info) {
		return fabrica.criarBolhaRocha();
	}

	private Bolha lerBolhaTriplo(String info) {
		return fabrica.criarBolhaTriploProjetil(lerBolha(info));
	}

	/**
	 * Converte o número de uma cor do ficheiro .nvl (de 1 a 6) numa Cor.
	 *
	 * @param texto o número da cor em texto (ex.: "5")
	 * @return a Cor correspondente (ex.: Cor.VERMELHO)
	 */
	private Cor lerCor(String texto) {
		int indice = Integer.parseInt(texto.trim()) - 1;
		return Cor.values()[indice];
	}

	/**
	 * Lê uma posição da grelha a partir da informação de um objetivo.
	 * Ex.: para "BOLHA,11,1" o info é ["BOLHA", "11", "1"].
	 *
	 * @param info o objetivo já partido pelas vírgulas
	 * @return a posição como Point (x = coluna, y = linha)
	 */
	private Point lerPosicao(String[] info) {
		int coluna = Integer.parseInt(info[1].trim());
		int linha = Integer.parseInt(info[2].trim());
		return new Point(coluna, linha);
	}
}