classdef DMCRegulator < discreteObject
    %object Summary of this class goes here
    %   Detailed explanation goes here
    
    properties
        D int32
        N int32 % Horyzont predykcji
        Nu int32 % Horyzont sterowania

        Phi (:,:) double
        Lmbd (:,:) double

        s (1,:) double

        Mp (:,:) double 
        M (:,:) double
        K (:,:) double

        du(1,:) double
        u(1,:)  double
    end

    methods
        function o = DMCRegulator(s, N, Nu, Lambda, Phi)
            o.N = N;
            o.Nu = Nu;
            o.D = length(s);
            o.Mp = StoMp(s, N);
            o.M = StoM(s, N, Nu);
            o.s = s;


            o.du = zeros(1, o.D-1);
            o.u = zeros(1, o.D-1);

            if nargin < 5
                Phi = eye(N);
            end
            if nargin < 4
                Lambda = eye(Nu);
            end

            o.Phi = Phi;
            o.Lmbd = Lambda;
            o.K = (o.M' * o.Phi * o.M + o.Lmbd)^-1 * o.M' * o.Phi;
        end

        function Y0 = calcY0(o, yk)
            Y0 = ones(o.N, 1).* yk + o.Mp * o.du(end:-1:1)';
        end


        function u = calc(o,y_v)
            arguments
                o DMCRegulator
                y_v (1, 2) double % (y, y_zad)
            end
            y = y_v(1, 1);
            y_zad = y_v(1, 2);
            Y_ZAD = ones(o.N, 1).* y_zad;

            Y0 = o.calcY0(y);
            dU = o.K * (Y_ZAD - Y0);
            du_k = dU(1, 1);

            dY = o.M * dU;

            o.du = [o.du(2:end), du_k];
            o.u  = [o.u(2:end), o.u(end) + du_k];
            u = o.u(end);
            
        end
    end
end