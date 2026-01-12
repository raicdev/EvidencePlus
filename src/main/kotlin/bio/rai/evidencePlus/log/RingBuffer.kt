package bio.rai.evidencePlus.log

class RingBuffer<T>(private val capacity: Int) {
    private val buffer: Array<Any?> = arrayOfNulls(capacity)
    private var size = 0
    private var nextIndex = 0

    @Synchronized
    fun add(item: T) {
        if (capacity <= 0) return
        buffer[nextIndex] = item
        nextIndex = (nextIndex + 1) % capacity
        if (size < capacity) {
            size++
        }
    }

    @Synchronized
    fun snapshot(): List<T> {
        val list = ArrayList<T>(size)
        for (i in 0 until size) {
            val rawIndex = nextIndex - size + i
            val index = if (rawIndex >= 0) rawIndex else rawIndex + capacity
            @Suppress("UNCHECKED_CAST")
            val item = buffer[index] as T?
            if (item != null) {
                list.add(item)
            }
        }
        return list
    }
}
