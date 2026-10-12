classdef ClosedLoop < discreteObject
    % Closed-loop controller combining a regulator and a plant

    properties
        regulator
        plant
        u (1,1) double = 0
    end

    methods
        function o = ClosedLoop(reg, plant)
            % reg - instance of a regulator (inherits discreteObject)
            % plant - instance of plant (inherits discreteObject)
            o.regulator = reg;
            o.plant = plant;
            o.u = 0;
            % keep own histories empty by default
            o.u_hist = [];
            o.y_hist = [];
        end

        function y = calc(o, y_zad)
            % Calculate one closed-loop step
            % y_zad - desired output (scalar)

            if nargin < 2
                error('ClosedLoop:calc requires target output y_zad');
            end

            % current measured output is the most recent plant output
            if isempty(o.plant.y_hist)
                y_curr = 0;
            else
                y_curr = o.plant.y_hist(1);
            end

            % ask regulator for control move (regulator expects [y, y_zad])
            u = o.regulator.calc([y_curr, y_zad]);

            % apply to plant and get new output
            y = o.plant.calc(u);

            % store last control
            o.u = u;
            % append histories (chronological: oldest...newest)
            o.y_hist = [o.y_hist, y];
            o.u_hist = [o.u_hist, u];
        end
    end
end
