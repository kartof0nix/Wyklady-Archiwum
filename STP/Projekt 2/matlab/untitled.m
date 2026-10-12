% Czyszczenie środowiska
clear; clc; close all;

%% 1. Definicja parametrów obiektu
Ko = 3.8;
To = 5;
T1 = 1.66;
T2 = 5.47;

%% 2. Definicja transmitancji G(s)
s = tf('s');

% Transmitancja bez opóźnienia
G_bez_opoznienia = Ko / ((T1*s + 1) * (T2*s + 1));

% Dodanie opóźnienia transportowego
G = G_bez_opoznienia;
G.InputDelay = To;

%% 3. Wykres odpowiedzi skokowej
figure('Name', 'Odpowiedź skokowa układu', 'NumberTitle', 'off');
step(G, 40); % Rysowanie odpowiedzi skokowej dla czasu do 40 sekund

% Estetyka wykresu
grid on;
title('Odpowiedź skokowa obiektu G(s)');
xlabel('Czas t [s]');
ylabel('Amplituda odpowiedzi y(t)');

%% 4. Wyświetlenie informacji o stabilności w konsoli
bieguny = pole(G);
if all(real(bieguny) < 0)
    fprintf('Obiekt jest asymptotycznie stabilny.\n');
else
    fprintf('Obiekt NIE jest asymptotycznie stabilny.\n');
end