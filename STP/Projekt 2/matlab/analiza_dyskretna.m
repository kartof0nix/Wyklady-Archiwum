%% ========================================================================
%% FUNKCJA ANALIZUJĄCA TRANSMITANCJĘ Z
%% ========================================================================
function analiza_dyskretna(G_z)
    % Funkcja sprawdza stabilność asymptotyczną transmitancji dyskretnej
    % oraz rysuje jej odpowiedź skokową.
    %
    % Wejście: G_z - obiekt typu tf (transmitancja w dziedzinie z)
    % Wyjście: brak (funkcja tylko wyświetla tekst i rysuje wykres)

    % 1. Pobranie biegunów układu dyskretnego
    bieguny = pole(G_z);
    
    % 2. Sprawdzenie warunku stabilności dla układów dyskretnych:
    % Układ jest asymptotycznie stabilny, gdy WSZYSTKIE jego bieguny
    % leżą wewnątrz okręgu jednostkowego na płaszczyźnie z (moduł < 1).
    jest_stabilny = all(abs(bieguny) < 1);
    
    % 3. Wyświetlenie wyników stabilności w oknie poleceń
    fprintf('--- Analiza stabilności układu dyskretnego ---\n');
    fprintf('Bieguny układu dyskretnego:\n');
    for i = 1:length(bieguny)
        fprintf('  z_%d = %s  (Moduł: %.4f)\n', i, num2str(bieguny(i)), abs(bieguny(i)));
    end
    fprintf('----------------------------------------------\n');
    
    if jest_stabilny
        fprintf('Status: Obiekt JEST asymptotycznie stabilny w dziedzinie z.\n');
    else
        fprintf('Status: Obiekt NIE JEST asymptotycznie stabilny w dziedzinie z.\n');
    end
    
    % 4. Rysowanie wykresu odpowiedzi skokowej
    figure('Name', 'Odpowiedź skokowa układu dyskretnego', 'NumberTitle', 'off');
    
    % W przypadku układów dyskretnych funkcja 'step' domyślnie rysuje 
    % wykres schodkowy (pomiędzy krokami próbkowania sygnał jest stały)
    step(G_z); 
    
    % Estetyka wykresu
    grid on;
    title('Odpowiedź skokowa obiektu G(z)');
    xlabel(['Czas t [s] (Okres próbkowania T_s = ', num2str(G_z.Ts), ' s)']);
    ylabel('Amplituda odpowiedzi y(k)');
end