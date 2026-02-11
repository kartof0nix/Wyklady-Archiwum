![](head.png)
  

| **Instytut Systemów**<br><br>**Elektronicznych** | **Elektronika w automatyce**<br><br>_2025_ |
| ------------------------------------------------ | ------------------------------------------ |
| Ćwiczenie 5: Stabilizatory napięcia stałego<br>  | _projekt_                                  |
| **Imię i nazwisko**                              | **Numer albumu**                           |
| Karol Bonat                                      | 336985                                     |

  
Wybór zestawu danych: 0
  

Dane do projektu:

| Napięcie _U__ref_ na wyjściu stabilizatora z układem TL431<br><br>[V] | Maksymalny prąd obciążenia $I_Omax$ stabilizatora z układem TL431<br><br>[mA] | $U_{WEmin}$<br><br>  <br><br>[V] | $U_{WEmax}$<br><br>  <br><br>[V] |
| -------------------------------------------------------------------- | ----------------------------------------------------------------------------- | -------------------------------- | -------------------------------- |
| 3,3                                                                  | 15                                                                            | 6.1                              | 8.1                              |




  ![Schemat ideowy projektowanego stabilizatora równoległego (wyjście to oczywiście $U_{ref}$)](schem.jpg)

  

# Obliczenia:

Aby wyznaczyć wartość należy przekształcić zależność napięcia $U_{KA}$ układu TL431 wynikającego z zastosowania WO:
Obliczenie $R_5$
$$U_{KA} = U_{REF} = 2.5V \cdot \frac{R_5}{R_6} \quad R6 = 10k\Omega $$

$$ R_5 = \frac{U_{REF} \cdot R_6 }{2.5V} = \frac{3.3V \cdot 10k\Omega}{2.5V} = 13.2 k\Omega$$
Oznacza to, że rzeczywiste napięcie $U_{ref}$ będzie wynosić $2.5V \cdot \frac{13k\Omega}{10k\Omega} = 3.25V$

Wyznaczenie $R_4$

Zgodnie z prawem Kirchhoffa i prawem Ohma:
$$I_{WE} = \frac{U_{WE} - U_{REF}}{R_S} \quad R_S = R_4 + R_8 $$

Jako że interesuje nas gwarancja $I_{Omax}$ dla $U_{WEmin}$ otrzymujemy zależność
$$ I_{WEmax} \leq \frac{U_{WEmin} - U_{ref}}{R_S} \quad I_{WEmax} = I_{Omax} + I_{Stab} $$
$$ R_S \leq \frac{U_{WEmin} - U_{ref}}{I_{Omax} + I_{stab}} \quad I_{stab} = 1mA $$
$$ R_S \leq \frac{6.1V - 3.25V}{15mA + 1mA} = 178 \Omega$$
$$R_4 = R_S - 100\Omega = 78\Omega $$

#### Obliczone (i zaokrąglone do szeregu E24) wartości:

  

$R_5$ = $13 k\Omega$  $R_4 = 75\Omega$  


### Stabilizator z 'pełną' pętlą sprzężenia zwrotnego:
$$R_1 = 0\Omega \quad  R_2 = \inf \Omega \quad R_3 = 0\Omega $$
(przyjmuje $R_3=0\Omega$ aby cały prąd wyjścia układu był pobierany z kolektora T1, a nie kolektora T2, czyli wyjścia WO).

Napięcie $U_{WY}$ oraz prąd $I_{Omax}$ tego stabilizatora:
$U_{WY} = U_{ref} = 3.25V$
$I_{Omax} = I_{Cmax} = 2A$ (ok. $400mA$ przez ograniczenie SZT) - zależy od maksymalnego prądu wyjścia tranzystora T1, ponieważ wzmacniacz operacyjny U1 steruje tranzystorem, oddzielając stabilizator od wyjścia równoległego stabilizatora.
  
### Stabilizator z 'niepełną' pętlą sprzężenia zwrotnego:
Jeżeli na wyjściu wcześniej zaprojektowanego stabilizatora ze sprzężeniem zwrotnym chcielibyśmy uzyskać napięcie wyjściowe wynoszące 8 V, to należy zastosować dzielnik napięciowy złożony z oporników _R1_ i _R2_ o następujących rezystancjach[1](#sdfootnote1sym):

Dobierając R1 i R2 należy uwzględnić dwa ograniczenia na ich szeregową rezystancję $R_E$
- Nie może być zbyt niska, ponieważ pobór wysokiego prądu wydzielałby dużą moc, i obniżałaby $I_{Cmax}$ układu. $1k\Omega$ powinno wystarczyć, ponieważ wtedy płynie przez nie prąd $\frac{8V}{1k\Omega} = 8mA$
- Nie może być zbyt wysoka, jako że wtedy przy odłączonym obciążeniu tranzystor może wejść w stan zatkania a napięcie wyjściowe może być inne od zadanego. Zakładając minimalny prąd emitera około $0.1mA$, $R_E$ nie powinno przekraczać $100k\Omega$

Zakładam więc $R_2 = 10k\Omega$, i wyznaczam $R_1$
$$U_{wy} = ( U_{ref} - 0.7V ) \cdot (1 + \frac{R_1}{R_2})$$
$$ R_1 = (\frac{U_{WY}}{U_{ref} - 0.7V} - 1) \cdot R_2$$
$$R_1= 21.3k\Omega \quad R_1' = 22k\Omega$$

$$R_2 = 10k\Omega$$

  


Po zastosowaniu tego dzielnika nastąpi pogorszenie współczynnika stabilizacji oraz pogorszenie rezystancji wyjściowej.

**Współczynnik stabilizacji** w pierwszym przypadku (pełne sprzężenie zwrotne ) to po prostu $S_{UREF}$, czyli takie samo jak dla stabilizatora równoległego .
W niepełnym sprzężeniu zwrotnym $S_U = S_{UREF} \cdot (1 + \frac{R_1}{R_2})$ czyli współczynnik stabilizacji ulega pogorszeniu.
**Rezystancja wejściowa** w przypadku pełnego sprzężenia zwrotnego to rezystancja wyjściowa wzmacniacza operacyjnego $R_{WO}$, co jest ogromną poprawą względem układu bez pętli sprzężenia zwrotnego ( w której rezystancja wyjściowa zależy od opornika $R_S$ i oporu wew. diody Zennera).
Jednak objęcie wyjścia niepełną pętlą sprzężenia zwrotnego powoduje że rezystancja wyjściowa pogarsza się do $R_{WO} + R_2 || R_1$ 

  
Ten stabilizator nie może pracować przy dotychczasowym zakresie zmian napięcia wejściowego, ponieważ układ zasilany jest z napięcia 6.1V - 8.1V, czyli $U_{WEmin} - U_{WY} = -1.9V < U_{CE} = 0V$


  

