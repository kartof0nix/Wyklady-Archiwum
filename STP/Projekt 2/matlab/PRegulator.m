classdef PRegulator < discreteObject
    % Simple proportional regulator: u = K*(y_zad - y)

    properties
        K double
    end

    methods
        function o = PRegulator(K)
            if nargin < 1
                K = 1;
            end
            o.K = K;
            o.u_hist = zeros(1, max(1,1));
            o.y_hist = zeros(1, max(1,1));
        end

        function u = calc(o, y_v)
            y = y_v(1);
            y_zad = y_v(2);
            u = o.K * (y_zad - y);

            % update simple histories (most recent first)
            o.u_hist = [u o.u_hist(1,1:end-1)];
            o.y_hist = [y o.y_hist(1,1:end-1)];
        end
    end
end
