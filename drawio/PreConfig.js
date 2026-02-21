// Разрешаем кастомные плагины
window.ALLOW_CUSTOM_PLUGINS = true;

// Инициализируем конфиг
window.DRAWIO_CONFIG = window.DRAWIO_CONFIG || {};
window.DRAWIO_PLUGINS = window.DRAWIO_PLUGINS || [];

// Добавляем плагин
if (!window.DRAWIO_PLUGINS.includes('comprehension')) {
  window.DRAWIO_PLUGINS.push('comprehension');
}

// Система логирования для плагинов
window.PluginLogger = {
  logs: [],
  
  log: function(level, plugin, message, data) {
    var logEntry = {
      timestamp: new Date().toISOString(),
      level: level,
      plugin: plugin,
      message: message,
      data: data
    };
    
    this.logs.push(logEntry);
    
    // Выводим в консоль с цветом
    var color = level === 'ERROR' ? 'red' : (level === 'WARN' ? 'orange' : 'green');
    console.log(`%c[${level}] ${plugin}: ${message}`, `color: ${color}; font-weight: bold;`, data || '');
    
    // Ограничиваем размер лога
    if (this.logs.length > 100) {
      this.logs.shift();
    }
  },
  
  error: function(plugin, message, data) {
    this.log('ERROR', plugin, message, data);
  },
  
  warn: function(plugin, message, data) {
    this.log('WARN', plugin, message, data);
  },
  
  info: function(plugin, message, data) {
    this.log('INFO', plugin, message, data);
  },
  
  getReport: function() {
    return this.logs;
  }
};

// Загрузчик плагинов
(function() {
  var loaderLogger = window.PluginLogger;
  loaderLogger.info('Loader', 'Plugin loader initialized');
  
  // Максимальное количество попыток загрузки
  var MAX_RETRIES = 3;
  var RETRY_DELAY = 1000; // 1 секунда
  
  // Ждем загрузки draw.io
  function waitForDrawio(retryCount) {
    retryCount = retryCount || 0;
    
    if (retryCount > 30) { // 30 * 100ms = 3 секунды
      loaderLogger.error('Loader', 'Draw.io initialization timeout');
      return;
    }
    
    if (typeof mxEditor !== 'undefined' || typeof Editor !== 'undefined') {
      loaderLogger.info('Loader', 'Draw.io detected, loading plugins...');
      loadCustomPlugins();
    } else {
      setTimeout(function() {
        waitForDrawio(retryCount + 1);
      }, 100);
    }
  }
  
  function loadCustomPlugins() {
    loaderLogger.info('Loader', 'Starting plugin loading process');
    
    // Загружаем каждый плагин
    window.DRAWIO_PLUGINS.forEach(function(pluginName) {
      loadPluginWithRetry(pluginName, 0);
    });
  }
  
  function loadPluginWithRetry(pluginName, retryCount) {
    retryCount = retryCount || 0;
    
    if (retryCount >= MAX_RETRIES) {
      loaderLogger.error('Loader', `Failed to load plugin "${pluginName}" after ${MAX_RETRIES} attempts`);
      
      // Показываем пользователю уведомление
      if (window.mxUtils && window.mxUtils.confirm) {
        // Только если draw.io уже загружен
        setTimeout(function() {
          if (confirm(`Plugin "${pluginName}" failed to load. Reload page?`)) {
            location.reload();
          }
        }, 1000);
      }
      return;
    }
    
    try {
      loaderLogger.info('Loader', `Loading plugin "${pluginName}" (attempt ${retryCount + 1}/${MAX_RETRIES})`);
      
      // Добавляем timestamp для избежания кэширования
      var script = document.createElement('script');
      script.src = 'plugins/' + pluginName + '.js?t=' + Date.now();
      script.async = false;
      
      script.onload = function() {
        loaderLogger.info('Loader', `Script loaded: ${pluginName}`);
        
        // Даем время на инициализацию
        setTimeout(function() {
          initializePlugin(pluginName, retryCount);
        }, 100);
      };
      
      script.onerror = function(e) {
        loaderLogger.error('Loader', `Failed to load script: ${pluginName}`, {
          error: e,
          url: script.src
        });
        
        // Пробуем альтернативный путь
        if (retryCount === 0) {
          loaderLogger.info('Loader', `Trying alternative path for ${pluginName}`);
          script.src = '/draw/plugins/' + pluginName + '.js?t=' + Date.now();
          document.head.appendChild(script);
        } else {
          // Пробуем снова после задержки
          setTimeout(function() {
            loadPluginWithRetry(pluginName, retryCount + 1);
          }, RETRY_DELAY);
        }
      };
      
      document.head.appendChild(script);
      
    } catch (e) {
      loaderLogger.error('Loader', `Error loading plugin "${pluginName}"`, e);
      
      // Пробуем снова
      setTimeout(function() {
        loadPluginWithRetry(pluginName, retryCount + 1);
      }, RETRY_DELAY);
    }
  }
  
  function initializePlugin(pluginName, retryCount) {
    try {
      loaderLogger.info('Loader', `Initializing plugin: ${pluginName}`);
      
      // Проверяем различные варианты имени плагина
      var possibleNames = [
        pluginName,
        pluginName.charAt(0).toUpperCase() + pluginName.slice(1) + 'Plugin',
        pluginName + 'Plugin',
        pluginName.toUpperCase() + '_PLUGIN',
        'Drawio' + pluginName.charAt(0).toUpperCase() + pluginName.slice(1)
      ];
      
      var pluginObject = null;
      var foundName = null;
      
      for (var i = 0; i < possibleNames.length; i++) {
        var name = possibleNames[i];
        if (window[name]) {
          pluginObject = window[name];
          foundName = name;
          loaderLogger.info('Loader', `Found plugin object as window.${foundName}`);
          break;
        }
      }
      
      // Расширенная диагностика
      if (!pluginObject) {
        loaderLogger.warn('Loader', `Plugin object not found in global scope`, {
          searchedNames: possibleNames,
          existingGlobals: Object.keys(window).filter(function(key) {
            return key.toLowerCase().includes(pluginName.toLowerCase());
          })
        });
        
        // Проверяем, зарегистрировался ли плагин через Draw.loadPlugin
        if (window.Draw && window.Draw.plugins) {
          if (window.Draw.plugins[pluginName]) {
            loaderLogger.info('Loader', `Plugin registered in Draw.plugins: ${pluginName}`);
            pluginObject = window.Draw.plugins[pluginName];
          } else {
            loaderLogger.info('Loader', 'Available Draw.plugins:', Object.keys(window.Draw.plugins));
          }
        }
        
        // Если плагин не найден, пробуем загрузить снова
        if (!pluginObject && retryCount < 2) {
          loaderLogger.info('Loader', `Plugin not initialized, retrying in 500ms...`);
          setTimeout(function() {
            initializePlugin(pluginName, retryCount + 1);
          }, 500);
          return;
        }
      }
      
      // Инициализация плагина
      if (pluginObject) {
        // Проверяем наличие метода init
        if (typeof pluginObject.init === 'function') {
          try {
            loaderLogger.info('Loader', `Calling init() for ${pluginName}`);
            
            // Пытаемся передать EditorUi если доступен
            var editorUi = window.editor || window.ui || (window.Draw && window.Draw.ui);
            
            var result = pluginObject.init(editorUi);
            
            if (result === false) {
              loaderLogger.warn('Loader', `Plugin ${pluginName} init returned false`, result);
            } else {
              loaderLogger.info('Loader', `Plugin ${pluginName} initialized successfully`);
            }
            
          } catch (initError) {
            loaderLogger.error('Loader', `Error in plugin.init() for ${pluginName}`, {
              error: initError.message,
              stack: initError.stack
            });
            
            // Ловим специфичные ошибки
            if (initError.message.includes('undefined') || initError.message.includes('null')) {
              loaderLogger.info('Loader', 'Missing dependencies, retrying after 1s...');
              setTimeout(function() {
                initializePlugin(pluginName, retryCount + 1);
              }, 1000);
            }
          }
        } else {
          loaderLogger.warn('Loader', `Plugin ${pluginName} has no init() method`, {
            type: typeof pluginObject,
            keys: Object.keys(pluginObject)
          });
          
          // Если нет init, но есть другие методы, пробуем их
          if (typeof pluginObject.start === 'function') {
            pluginObject.start();
            loaderLogger.info('Loader', `Called start() for ${pluginName}`);
          } else if (typeof pluginObject.run === 'function') {
            pluginObject.run();
            loaderLogger.info('Loader', `Called run() for ${pluginName}`);
          }
        }
      } else {
        loaderLogger.error('Loader', `Could not initialize plugin: ${pluginName} after ${retryCount + 1} attempts`);
        
        // Проверяем, загрузился ли скрипт вообще
        var scripts = document.querySelectorAll('script[src*="' + pluginName + '"]');
        loaderLogger.info('Loader', `Script tags for ${pluginName}:`, scripts.length);
        
        if (scripts.length === 0) {
          loaderLogger.error('Loader', `No script tag found for ${pluginName}`);
        } else {
          loaderLogger.info('Loader', `Script found but plugin not in window`, {
            scriptSrc: scripts[0] ? scripts[0].src : 'none'
          });
        }
      }
      
    } catch (e) {
      loaderLogger.error('Loader', `Critical error initializing ${pluginName}`, {
        error: e.message,
        stack: e.stack
      });
    }
  }
  
  // Запускаем после полной загрузки страницы
  if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', function() {
      loaderLogger.info('Loader', 'DOMContentLoaded fired');
      waitForDrawio();
    });
  } else {
    loaderLogger.info('Loader', 'Document already loaded');
    waitForDrawio();
  }
  
  // Дополнительная страховка - загрузка после window.load
  window.addEventListener('load', function() {
    loaderLogger.info('Loader', 'Window load event fired');
    
    // Проверяем, загрузились ли плагины
    setTimeout(function() {
      window.DRAWIO_PLUGINS.forEach(function(pluginName) {
        if (!window[pluginName] && !window[pluginName + 'Plugin']) {
          loaderLogger.warn('Loader', `Plugin ${pluginName} still not loaded after window.load`);
          // Пробуем загрузить еще раз
          loadPluginWithRetry(pluginName, 0);
        }
      });
    }, 2000);
  });
})();