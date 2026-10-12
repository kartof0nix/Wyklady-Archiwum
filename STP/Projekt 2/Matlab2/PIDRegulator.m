classdef PIDRegulator < discreteObject
    % PIDRegulator implements an incremental discrete PID controller.
    %
    % The controller uses the standard difference form:
    %   u(k) = u(k-1) + r0*e(k) + r1*e(k-1) + r2*e(k-2)
    % where e(k)=y_zad(k)-y(k)

    properties
        r0 double
        r1 double
        r2 double

        e_hist (1,3) double
        u_prev (1,1) double
    end

    methods
        function o = PIDRegulator(r0, r1, r2)
            if nargin < 1
                r0 = 0;
            end
            if nargin < 2
                r1 = 0;
            end
            if nargin < 3
                r2 = 0;
            end

            o.r0 = r0;
            o.r1 = r1;
            o.r2 = r2;
            o.e_hist = zeros(1, 3);
            o.u_prev = 0;

            o.u_hist = [];
            o.y_hist = [];
        end

        function u = calc(o, y_v)
            arguments
                o PIDRegulator
                y_v (1, 2) double % [y, y_zad]
            end

            y = y_v(1);
            y_zad = y_v(2);
            e = y_zad - y;

            % shift error history: newest at the beginning
            o.e_hist = [e, o.e_hist(1:2)];
            u = o.u_prev + o.r0 * o.e_hist(1) + o.r1 * o.e_hist(2) + o.r2 * o.e_hist(3);
            o.u_prev = u;

            o.y_hist = [o.y_hist, y];
            o.u_hist = [o.u_hist, u];
        end
    end
end
