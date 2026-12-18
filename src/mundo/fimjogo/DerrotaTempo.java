package mundo.fimjogo;

import mundo.Mundo;


/**
 * Objetivo de DERROTA: limite de tempo.
 * No ficheiro .nvl aparece como: TEMPO,seg  (seg = segundos disponíveis)
 *
 * É uma FOLHA do padrão Composite.
 */
public class DerrotaTempo implements Objetivo{
	
	private long limiteMs;

	 public DerrotaTempo(int segundos) {
	        // 1 segundo = 1000 milissegundos.
	        // O "L" em 1000L diz ao Java que é um long: assim a multiplicação
	        // é feita em long e não há risco de o resultado "não caber" num int.
	        this.limiteMs = segundos * 1000L;
	    }
	 
	@Override
	public boolean atingido(Mundo m) {
		// TODO Auto-generated method stub
		return m.tempoJogo() > limiteMs;
	}

}
