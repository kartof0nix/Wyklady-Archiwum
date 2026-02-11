| ![](head.bmp) |
| ------------- |
  
| **Instytut Systemów**<br>**Elektronicznych**             | **Elektronika w automatyce**<br>_2025_ |
| -------------------------------------------------------- | -------------------------------------- |
| **Ćwiczenie 2: Wzmacniacz jednotranzystorowy** _projekt_ |                                        |
|                                                          |                                        |
| **Imię i nazwisko**                                      | **Numer albumu**                       |
| Karol Bonat                                              | 336985                                 |

Wybór zestawu danych: 7

Dane do projektu (z tabeli „WS_dane_projektowe.pdf”)

| **Napięcie _UDD_** | **Prąd _IDQ_** | **Rezystancja wejściowa _RWE_** |
| ------------------ | -------------- | ------------------------------- |
| 12                 | 10             | 30                              |



# 1. Określenie wartości parametrów tranzystora $U_T$ i $K_p$

Do określenia wartości parametrów, importuję danę do matlab. Uruchamiam aproksymację kwadratową na tych danych z postacią funkcji:

$$y(u) = (b*(u-ut)^2)/2$$

Matlab zwraca wtedy poniższą tabelę parametrów:

|         | Value   | Lower  | Upper  |
| ------- | ------- | ------ | ------ |
| $\beta$ | 0.28444 | 0.2775 | 0.2912 |
| ut      | 1.6133  | 1.6098 | 1.6168 |
|         |         |        |        |

Można stąd wyczytać parametry:
$U_T = 1.61$
$K_p = 0.284$

Dane pomiarowe mogą mieć przesunięte $U_T$ co trzeba uwzględnić w projektowaniu. Parametr $\beta$ natomiast jest w miarę dokładnie - i to z dokładnością $ERR_\beta = \sqrt{ERR_u}$  jako że jest podnoszona do kwadratu.



# 2. Projekt wzmacniacza jednotranzystorowego w układzie wspólnego źródła

Projekt ma spełniać poniższe założenia:
- Prąd tranzystora w punkcie pracy powinien być możliwie bliski zadanej wartości I_{DQ}.
- Napięcie $U_{DSQ}$ tranzystora powinno być mniej więcej połową napięcia panującego pomiędzy źródłem tranzystora a zasilaniem.
- Załóż, że rezystancja RO obciążenia dołączonego do wyjścia projektowanego wzmacniacza
jest bardzo duża.

Schemat ideowy projektowanego wzmacniacza jednotranzystorowego

![](schemat.bmp)

Skoro można założyć że $R_D$ jest bardzo wysokie, można przyjąć $U_D = U_{DD}$
Podstawową zależnością do rozważenia jest tu:

$$I_D = (\beta*(U_{GS}-U_{T})^2)/2$$
$$U_{GS} = U_{G} - I_D * R_S$$
Chcemy zadać wartości:
$I_D = 10mA$

## Napięcie $U_{G}$ i dzielnik napięcia

Zakładam że $U_{G}$ = 4 V jako że rozrzut $U_T$ jest aż do $3V$ - a za to będzie mały prąd pobierany na sterowanie. Karta  katalogowa mówi że dla $U_{GS} = 4V$ mamy natężenie $I_D = 400mA$ czyli spory zapas dla tego ćwiczenia,. 


Założę że $R_{we}$ odnosi się do rezystancji źródła wzmacniacza , czyli $R_{we} = \frac{R_2 R_1}{R_2 + R_1}$ = $30k\Omega$

Drugim warunkiem jest:
$U_G = U_{DD} * \frac{R_2}{R_1 + R_2}$
$$ \frac{R_2}{R_1 + R_2} = \frac{1}{3} $$
$$ \frac{R_2 R_1}{R_2 + R_1} = 30k\Omega$$
Po przemnożeniu pierwszego równania przez $R_1$ otrzymamy
$$ \frac{1}{3} R_1 = 30k\Omega$$
	$$ R_1 = 90k\Omega$$
$$ \frac{2}{3} R_2 = \frac{1}{3} R_1 $$
$$ R_2 = \frac{R_1 }{2} = 45k\Omega $$

## $R_D$ i $R_S$

Z wzoru na prąd drenu MOSFET nasycony wynika:
$$ \sqrt{\frac{ 2 * I_{DQ} }{ \beta}} + U_T = U_{GS}$$
A ze wzoru na napięcie bramki:
$$ R_S = \frac{U_G - U_{GS}}{I_D} = \frac{U_G - U_T - \sqrt{\frac{ 2 * I_{DQ} }{ \beta}}}{I_{DQ}}  $$
Podstawiając dane $((4-1.6-(2*0.01/B)^{0.5}))/0.01$  otrzymamy:
$$ R_S = 213\Omega $$
co można zaokrąglić do $200\Omega$

Znając $I_D$ należy też dobrać $R_D$ tak aby był odpowiedni spadek napięcia względem $U_{SDD}$ między żródłem a zasilaniem.
$$U_{SDD} = U_{DD} - U_S = U_{DD} - I_D R_S = 12v - 213\Omega \cdot 0.1mA = 9.8V $$

$$R_D = 4.5V / 10mA = 2.25\Omega$$
Można to interpretować tak że w tym punkcie pracy 

# 3. Obliczenie wzmocnienia
Zgodnie ze slajdami
$$ g_m = \beta * (U_{GS} - {U_T}) $$
Możemy łatwo wyznaczyć $U_{GS} - U_T$ dzięki analize prądu na zródle MOS:
$$ U_{GS} - U_T = U_G - U_S - U_T = 4V - 1.6V - 213\Omega \cdot 10mA = 0.27V $$
$$g_m = 0.085$$
Tak więc aby obliczyć współczynik wzmocnienia należy wyznaczyć ile zmiana natężenia zmieni napięcie wyjściowe:

$$k [1] = g_m * R_D = 38$$

# 4. Wpływ zwiększenia obciążenia
Zwiększenie obciążenia będzie powodować zmniejszenie 'realnego' $R_D$ co będzie powodować zmniejszenie współczynnika wzmocnienia. 

