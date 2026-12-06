#include <iostream>
#include <string>
#include <vector>
#include <algorithm>
using namespace std;

// Draw ASCII waveform graph from half-bit levels (-1 = -V, 0 = 0V, +1 = +V)
void drawGraph(const string& title, const string& bits, const vector<int>& levels) {
    cout << "\n" << title << "\n     ";
    for (char b : bits) cout << "   " << b << "    ";
    cout << "\n";

    int rows[3] = {1, 0, -1};
    string labels[3] = {"+V | ", " 0 | ", "-V | "};

    for (int r = 0; r < 3; r++) {
        int rowVal = rows[r];
        cout << labels[r];
        for (size_t i = 0; i < levels.size(); i++) {
            if (i > 0) {
                int lo = min(levels[i - 1], levels[i]);
                int hi = max(levels[i - 1], levels[i]);
                cout << ((levels[i - 1] != levels[i] && rowVal >= lo && rowVal <= hi) ? "|" : " ");
            }
            cout << (levels[i] == rowVal ? "---" : "   ");
        }
        cout << "\n";
    }
}

vector<int> unipolarNRZ(const string& bits) {
    vector<int> v;
    for (char b : bits) { int x = (b == '1') ? 1 : 0; v.push_back(x); v.push_back(x); }
    return v;
}

vector<int> polarNRZ(const string& bits) {
    vector<int> v;
    for (char b : bits) { int x = (b == '1') ? 1 : -1; v.push_back(x); v.push_back(x); }
    return v;
}

vector<int> nrzInverted(const string& bits) {
    vector<int> v;
    int lvl = 1;
    for (char b : bits) {
        if (b == '1') lvl = -lvl;
        v.push_back(lvl); v.push_back(lvl);
    }
    return v;
}

vector<int> bipolarAMI(const string& bits) {
    vector<int> v;
    int lastOne = -1;
    for (char b : bits) {
        int x = 0;
        if (b == '1') { lastOne = -lastOne; x = lastOne; }
        v.push_back(x); v.push_back(x);
    }
    return v;
}

vector<int> manchester(const string& bits) {
    vector<int> v;
    for (char b : bits) {
        if (b == '0') { v.push_back(1); v.push_back(-1); }
        else          { v.push_back(-1); v.push_back(1); }
    }
    return v;
}

vector<int> diffManchester(const string& bits) {
    vector<int> v;
    int prevSecond = 1;
    for (char b : bits) {
        int first = (b == '0') ? -prevSecond : prevSecond;
        int second = -first;
        v.push_back(first); v.push_back(second);
        prevSecond = second;
    }
    return v;
}

int main() {
    string bits;
    cout << "Enter binary data (e.g. 1011001): ";
    cin >> bits;

    int choice;
    do {
        cout << "\n--- Line Coding Menu ---\n"
             << "1. Unipolar NRZ\n"
             << "2. Polar NRZ\n"
             << "3. NRZ Inverted (NRZ-I)\n"
             << "4. Bipolar (AMI)\n"
             << "5. Manchester\n"
             << "6. Differential Manchester\n"
             << "7. Show All\n"
             << "0. Exit\n"
             << "Enter choice: ";
        cin >> choice;

        switch (choice) {
            case 1: drawGraph("Unipolar NRZ", bits, unipolarNRZ(bits)); break;
            case 2: drawGraph("Polar NRZ", bits, polarNRZ(bits)); break;
            case 3: drawGraph("NRZ Inverted (NRZ-I)", bits, nrzInverted(bits)); break;
            case 4: drawGraph("Bipolar AMI", bits, bipolarAMI(bits)); break;
            case 5: drawGraph("Manchester", bits, manchester(bits)); break;
            case 6: drawGraph("Differential Manchester", bits, diffManchester(bits)); break;
            case 7:
                drawGraph("Unipolar NRZ", bits, unipolarNRZ(bits));
                drawGraph("Polar NRZ", bits, polarNRZ(bits));
                drawGraph("NRZ Inverted (NRZ-I)", bits, nrzInverted(bits));
                drawGraph("Bipolar AMI", bits, bipolarAMI(bits));
                drawGraph("Manchester", bits, manchester(bits));
                drawGraph("Differential Manchester", bits, diffManchester(bits));
                break;
            case 0: break;
            default: cout << "Invalid choice!\n";
        }
    } while (choice != 0);

    return 0;
}

