classdef testDMCRegulator < matlab.unittest.TestCase

    methods (Test)

        function testCalcY0ZeroInput(testCase)
            % If du = 0, output should be flat yk

            s = [1 1];              % simple step response
            N = 3;
            Nu = 2;

            reg = DMCRegulator(s, N, Nu);

            reg.du = [0];         % no past input change

            yk = 2;

            Y0 = reg.calcY0(yk);

            expected = yk * ones(N, 1);

            testCase.verifyEqual(Y0, expected, 'AbsTol', 1e-12);
        end


        function testCalcY0Shape(testCase)
            % Output must always be 1xN

            s = [1 0];
            N = 4;
            Nu = 2;

            reg = DMCRegulator(s, N, Nu);

            reg.du = [1];

            Y0 = reg.calcY0(1);

            testCase.verifySize(Y0, [N 1]);
        end


        function testCalcY0EffectOfDu(testCase)
            % Ensure du actually affects result

            s = [1 0.5 0.2];
            N = 3;
            Nu = 2;

            reg = DMCRegulator(s, N, Nu);

            

            reg.du = [0 1];

            yk = 0;

            Y0 = reg.calcY0(yk);

            expected = [-0.5 -0.8 -0.8]'; % because Mp * [0 1]' (reversed du)

            testCase.verifyEqual(Y0, expected, 'AbsTol', 1e-12);
        end


        function testCalcUpdatesDuAndU(testCase)

            % --- Arrange ---
            s = [1 0.5 0.7];
            N = 3;
            Nu = 2;

            reg = DMCRegulator(s, N, Nu);


            y = 1;
            y_zad = 2;

            % expected structure reasoning:
            % first call should produce some scalar u
            % we don't assume exact value, only state consistency

            % --- Act ---
            u_out = reg.calc([y, y_zad]);

            % --- Assert: du size and shift behavior ---
            testCase.verifySize(reg.du, [1, reg.D-1]);

            % last element must equal newest control move
            testCase.verifyEqual(reg.du(end), u_out, 'AbsTol', 1e-12);

            % shift consistency: previous elements moved left
            testCase.verifyEqual(reg.du(1:end-1), [0 reg.du(1:end-2)], 'AbsTol', 1e-12);

            % --- Assert: u history update ---
            testCase.verifySize(reg.u, [1, reg.D-1]);

            % last element must be accumulated input
            expected_u_last = reg.u(end-1) + u_out;
            testCase.verifyEqual(reg.u(end), expected_u_last, 'AbsTol', 1e-12);

        end

    end
end