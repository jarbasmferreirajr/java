import java.util.Arrays;

/**
 * Bubble Sort otimizado: a ordenação é interrompida assim que uma passada
 * completa termina sem nenhuma troca, pois isso significa que o array
 * já está ordenado.
 *
 * Adaptado de https://www.geeksforgeeks.org/bubble-sort/
 */
public class BubbleSort {

    public static void sort(int[] numbers) {
        for (int sortedCount = 0; sortedCount < numbers.length - 1; sortedCount++) {
            int unsortedLength = numbers.length - sortedCount;
            boolean swapped = bubbleLargestToEnd(numbers, unsortedLength);
            if (!swapped) {
                return;
            }
        }
    }

    /**
     * Percorre a parte ainda não ordenada trocando vizinhos fora de ordem,
     * o que leva o maior valor dessa parte para a última posição dela.
     *
     * @return true se pelo menos uma troca foi feita
     */
    private static boolean bubbleLargestToEnd(int[] numbers, int unsortedLength) {
        boolean swapped = false;
        for (int i = 0; i < unsortedLength - 1; i++) {
            if (numbers[i] > numbers[i + 1]) {
                swap(numbers, i, i + 1);
                swapped = true;
            }
        }
        return swapped;
    }

    private static void swap(int[] numbers, int first, int second) {
        int temp = numbers[first];
        numbers[first] = numbers[second];
        numbers[second] = temp;
    }

    public static void main(String[] args) {
        int[] numbers = {64, 34, 25, 12, 22, 11, 90};
        sort(numbers);
        System.out.println("Array ordenado: " + Arrays.toString(numbers));
    }
}
