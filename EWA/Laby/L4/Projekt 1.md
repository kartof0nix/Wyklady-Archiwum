
![[EWA/Laby/L4/schem.png]]
  

| **Instytut Systemów**<br><br>**Elektronicznych**  | **Elektronika w automatyce**<br><br>_2025_ |                  |
| ------------------------------------------------- | ------------------------------------------ | ---------------- |
| **Ćwiczenie 4: Układ różnicowy**<br><br>_projekt_ |                                            |                  |
| **Imię i nazwisko**                               |                                            | **Numer albumu** |
| Karol Bonat                                       |                                            | 336985           |

  
Wybór zestawu danych:
$$ (336985 * 1.15) ** 0.5 = 622.5212 $$

Zestaw danych numer  2
  
Dane do projektu:
  
|                                                                    |                                                              |                                                                               |                                                                             |
| ------------------------------------------------------------------ | ------------------------------------------------------------ | ----------------------------------------------------------------------------- | --------------------------------------------------------------------------- |
| **Wzmocnienie napięciowe**<br><br>_**k**__**ur**_<br><br>**[V/V]** | **Prąd** **emiterów**<br><br>_**I**__**EE**_<br><br>**[mA]** | **Napięcie zasilania od strony kolektorów**<br><br>**_U__CC_**<br><br>**[V]** | **Napięcie zasilania od strony emiterów**<br><br>**_U__EE_**<br><br>**[V]** |
| 55                                                                 | 2.3                                                          | 11                                                                            | -11                                                                         |

## Schemat
Sygnał symetryczny, czyli 1/2 EG i -1/2 Eg

![Schemat](EWA/Laby/L4/schem.png)
Dodatkowo w obliczeniach przyjmuję $R_E = 0$ ponieważ dopiero dalsza częśc instrukcji zakłada ich obecność 

## Wyznaczenie punktu pracy - $r_e$
  
  Jako że nie mam dostępu do konkretnego modelu tranzystora użytego przy realizacji, przy obliczaniu zakresu pracy liniowej  założę $φT​=25 mV$ - będzie ono opatrzone niepewnością paru procent.
  $$g_m = \frac{I_c}{\phi_T} = \frac{1.15}{25} \approx 0.046\,S$$
  

## Wyznaczenie $R_C$ i wzmocnienia właściwego
Założę symetryczną budowę układu - $R_{C1} = R_{C2} = R_{C}$, ponieważ upraszcza to obliczenia. 

We wszystkich kolejnych rozważaniach należy pamiętać, że $r_{e}$ jest obarczone niepewnością $\phi_T$

Aby otrzymać zadane wzmocnienie korzystam ze wzoru:
$$k_{ur} = \pm{R_C \cdot g_m}$$
Stąd
$$R_C = |k_{ur}| \cdot {g_m} = 55 \cdot {0.046}  = 1195\Omega$$
Dorównując wartość do szeregu E24 otrzymujemy $R_C = 1.2k\Omega$.
Co oznacza że w przybliżeniu wzmocnienie liczone z dobranej wartości wynosi
$$k_{ur} = \frac{R_C \cdot g_m}{2} = {1.2k \cdot 0.046} = 55.2$$
## Użyteczny zakres $u_s$


### Dolne ograniczenie składowej wspólnej

Dolne ograniczenie napięcia składowej wspólnej wynika z dwóch warunków:

1. **Przewodzenie złącz baza–emiter tranzystorów różnicowych**

   Aby tranzystory przewodziły, napięcie na bazach musi spełniać:
   $$
   U_{B} > U_{E} + V_{BE}
   $$

2. **Zdolność regulacji źródła prądowego (compliance voltage)**

   Źródło prądowe zastosowane w module DUR wymaga minimalnego napięcia na swoim wyjściu - też jest zbudowane na tranzystorze bipolarnym:

   $$
   U_{E} > U_{EE} + U_{EC}
   $$

Zatem minimalne napięcie składowej wspólnej dla $U_{EE} = -11\ \text{V}$:
$$
U_{CM,\min} \approx -11 + 0.7V + 0.2V \approx -10\ \text{V}
$$

### Górne ograniczenie składowej wspólnej

Górne ograniczenie napięcia składowej wspólnej wynika z warunku zachowania odpowiedniego napięcia kolektor–emiter tranzystorów różnicowych.

Napięcie kolektora w punkcie pracy wynosi:
[
U_C = U_{CC} - I_C R_C = 11V - 1.15 * 1.2 = 11V - 1.4V = 9.6V
]

Aby tranzystor pozostał w zakresie aktywnym:
$ U_B <= U_C - 0.2 = 9.4V$
Oznacza to że składowa stała < 9.4V będzie OK.

Po przekroczeniu tej wartości tranzystory wchodzą w nasycenie, co powoduje zanik liniowego wzmocnienia sygnału różnicowego.