
| **Instytut Systemów**<br><br>**Elektronicznych**        | **Elektronika w automatyce**<br><br>_2025_ |                  |
| ------------------------------------------------------- | ------------------------------------------ | ---------------- |
| **Ćwiczenie 3: Wzmacniacz operacyjny**<br><br>_projekt_ |                                            |                  |
| **Imię i nazwisko**                                     |                                            | **Numer albumu** |
| Karol Bonat                                             |                                            | 336985           |
|                                                         |                                            |                  |

  
Wybór zestawu danych:
Zestaw danych numer  2
  
Dane do projektu:
  
| **Wzmocnienie napięciowe** _**k**__**u**_<br><br>**[V/V]** | **Rezystancja** _**R2**_<br><br>$[k\Omega]$ | **Napięcie zasilania** ±$U_Z$<br><br>**[V]** | **Konfiguracja**<br><br>**(odwr. / nieodwr.)** |
| ---------------------------------------------------------- | ------------------------------------------- | -------------------------------------------- | ---------------------------------------------- |
| 45                                                         | 3                                           | 11                                           | odwracający                                    |

## 1. Schemat ideowy projektowanego układu:

![Schemat](EWA/Laby/L3/schem.png)
  


### Wyprowadzenie wzmocnienia (jak na wykładzie)


**Oznaczenia:** $U_0 =U_o = U_{wy}$ 
$$u_+ = 0$$
$$U_o = -U_- * k_0 $$
$$ - \frac{U_0}{k_0} = E_g  + (U_o - E_g) \frac{R_1}{R_1+R_2}  $$ $$ - U_0 (\frac{1}{k} - \frac{R_1}{R_1+R_2}) = E_g (1 - \frac{R_1}{R_1+R_2}) $$
$$ \frac{U_0}{E_g} = - \frac{(1 -\frac{R_1}{R_1+R_2})}{\frac{1}{k} - \frac{R_1}{R_1+R_2}}  = \frac{R_1 + R_2 - R_1}{\frac{R_1+R_2}{k_0} - R_1} \longrightarrow -\frac{R_2}{R_1} $$
  
### Osiągnięcie zadanego wzmocnienia:
Należy zauważyć że jako to wzmacniacz odwracający wzmocnienie k jest ujemne.
$$\frac{-R_2}{R_1} = k_u $$
$$ R_1 = \frac{-R_2}{k_u} = \frac{-3k\Omega}{-45} = 66.6 \Omega$$

### Wzmocnienie z szeregu E24

$$ r_1 = 68\Omega $$
$$k' = \frac{-R_2}{r_1} = 44.1 $$

Wybieram najbliższy opornik $r_1$ który niewielie zmniejszy wzmocnienie. Opornik $3k\Omega$ jest już w szeregu.

**TODO** **TODO** **TODO** **TODO** **TODO** 
opornik $R_3$ niezbędny

Opornik $R_3$ jest zbędny i może być zastąpiony zworką (lub może też mieć dowolną wartość nie powodującą szumów) - zależy nam na jak najlepszym przybliżeniu idealnego wzmacniacza operacyjnego - czyli rozwarciu wejść wzmacniacza - i zwarciu wyjścia '+' do masy. Opór wewnętrzny OPA2227 jest w $G\Omega$ więc przybliżenie możemy uznać za dostatecznie dobre gdy zastąpimy opornik $R_3$ zworką. 

## 3. Przewidywana górna częstotliwość graniczna _$f_g$_:
Wyznaczenie częstotliwości samego wzmacniacza jest względnie proste - należy podzielić $f_T$ przez wzmocnienie $$K_0 = 10^{A_{OL}/20} = 10^{160/20} = 10^8 $$$$  f_g = \frac{f_T}{k_0} = \frac{8*10^6Hz}{10^8} = 0.08Hz$$
Jest bardzo niska częstotliwość ale zgadza się ona z tym co podaje producent w karcie katalogowej - jest to największa częstotliwość dla której wzmocnienie nie spada.
![wyk](Z1.png)
Co do układu wzmacniacza z  pętlą sprzężenia zwrotnego, minimalna częstotliwość znacznie rośnie ze względu na niższe wzmocnienie układu:

$$  f_{gf} = f_T \frac{1}{|k_{uf}| + 1} = \frac{8*10^6Hz}{45} = 0.17MHz$$
Jednak dla częstotliwości powyżej 0.17 MHz wzmocnienie będzie ograniczone tak jak w WO bez pętli sprzężenia, czyli do ok. 40dB


  

## 4. Maksymalna amplituda sygnału sinusoidalnego o częstotliwości $f_g$:
Maksymalna amplituda sygnału dla której nie występuje efekt slew rate spełnia założenie:

$$2*\pi*f*U_{wy} = SR$$
$$U_{wy} = \frac{SR}{2*\pi*f}$$
  $$U_{wy} = \frac{SR}{2*\pi*f}$$

Górna granica slew-rate wynosi zatem
$$ U_{wy} = \frac{2.3}{2 \pi * 0.17} = 0.63 V $$
  





## 5. „Słowniczek oznaczeń”:
Dzięki przekaźnikom K1 i K2 można wybrać obecnie używany wzmacniacz operacyjny. 

Aby poprawnie połączyć płytkę w konfiguracji wzmacniacza odwracającego należy podłączyć:

Z3 = R3
Z5, Z6 rozwarcie

Z2 = R2
Z4 = R1
Z1 zwarcie
Z7 rozwarcie
SW1 na pozycję odwracający a SW 3 na pozycję A


